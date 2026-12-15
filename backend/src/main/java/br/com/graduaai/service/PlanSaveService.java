package br.com.graduaai.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Collectors;

import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.DraftCreateRequest;
import br.com.graduaai.dto.DraftUpdateRequest;
import br.com.graduaai.dto.HistoryRequest;
import br.com.graduaai.dto.SavedPlanResponse;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.Activity;
import br.com.graduaai.model.Attempt;
import br.com.graduaai.model.AttemptResult;
import br.com.graduaai.model.AttemptSource;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.Enrollment;
import br.com.graduaai.model.EnrollmentStatus;
import br.com.graduaai.model.Plan;
import br.com.graduaai.model.PlanAdjustment;
import br.com.graduaai.model.Student;
import br.com.graduaai.model.StudentTerm;
import br.com.graduaai.model.StudentTermStatus;
import br.com.graduaai.model.Track;
import br.com.graduaai.repository.AttemptRepository;
import br.com.graduaai.repository.CurriculumRepository;
import br.com.graduaai.repository.EnrollmentRepository;
import br.com.graduaai.repository.PlanAdjustmentRepository;
import br.com.graduaai.repository.PlanRepository;
import br.com.graduaai.repository.StudentRepository;
import br.com.graduaai.repository.StudentTermRepository;
import br.com.graduaai.repository.UserRepository;
import br.com.graduaai.service.support.DraftOwner;
import br.com.graduaai.service.support.Semester;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class PlanSaveService {
	static final int MAX_ACTIVE_COURSES = 3;
	static final int MAX_DRAFTS_PER_HOUR = 20;

	private final UserRepository users;
	private final StudentRepository students;
	private final CurriculumRepository curricula;
	private final EnrollmentRepository enrollments;
	private final StudentTermRepository studentTerms;
	private final AttemptRepository attempts;
	private final PlanRepository plans;
	private final PlanAdjustmentRepository adjustments;
	private final Clock clock;
	private final TermCalendar calendar;

	public UUID createDraft(DraftOwner owner, DraftCreateRequest request) {
		var student = owner.userId() == null ? null : student(owner.userId());
		var hourAgo = Instant.now().minus(Duration.ofHours(1));
		long recent = student == null
				? enrollments.countByStatusAndDraftTokenHashAndCreatedAtAfter(EnrollmentStatus.DRAFT, owner.tokenHash(), hourAgo)
				: enrollments.countByStatusAndStudentAndCreatedAtAfter(EnrollmentStatus.DRAFT, student, hourAgo);
		if (recent >= MAX_DRAFTS_PER_HOUR) {
			throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, "draft.too-many");
		}
		// O ingresso ainda não foi perguntado: começa como calouro do semestre atual.
		var curriculum = curriculum(request.course(), request.curriculum());
		var entry = calendar.current(curriculum.getCourse().getInstitution()).term().code();
		var enrollment = enrollments.save(Enrollment.draft(student, owner.tokenHash(), curriculum, entry));
		return plans.save(Plan.main(enrollment)).getPublicId();
	}

	public void updateDraft(DraftOwner owner, UUID id, DraftUpdateRequest request) {
		var plan = ownDraft(owner, id);
		var enrollment = plan.getEnrollment();
		if (request.course() != null) {
			var curriculum = curriculum(request.course(), request.curriculum());
			if (!curriculum.equals(enrollment.getCurriculum())) {
				enrollment.moveTo(curriculum, enrollment.getEntryTerm());
				studentTerms.deleteByEnrollment(enrollment);
				studentTerms.flush();
				plan.choose(null, plan.getMaxHoursPerTerm(), plan.getMaxComponentsPerTerm());
			}
		}
		var curriculum = enrollment.getCurriculum();
		var next = calendar.planStart(enrollment);
		Map<String, Done> history = null;
		if (request.entry() != null && !request.entry().equals(enrollment.getEntryTerm())) {
			var entry = Semester.parse(request.entry());
			if (entry.isAfter(next)) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.entry.future", next.code());
			}
			history = currentHistory(enrollment, curriculum);
			enrollment.moveTo(curriculum, request.entry());
		}
		if (request.history() != null) {
			history = history(curriculum, request.history().doneOrEmpty(), request.history().activityHoursOrEmpty());
		}
		if (history != null) {
			rebuildHistory(enrollment, Semester.parse(enrollment.getEntryTerm()), next, history);
		}
		if (request.preferences() != null) {
			var preferences = request.preferences();
			plan.choose(track(curriculum, preferences.track()), preferences.maxHours(),
					preferences.maxCourses() == null ? null : preferences.maxCourses().shortValue());
		}
		enrollment.changed();
	}

	public SavedPlanResponse saveDraft(DraftOwner owner, UUID id, boolean replace) {
		var student = student(owner.userId());
		var plan = plans.findByPublicId(id).orElseThrow(() -> new NotFoundException("plan.not-found"));
		var enrollment = plan.getEnrollment();
		var curriculum = enrollment.getCurriculum();
		var saved = new SavedPlanResponse(id, curriculum.getCourse().getSlug(), curriculum.getCode(), false);
		if (enrollment.isActive() && student.equals(enrollment.getStudent())) {
			return saved;
		}
		if (!enrollment.isDraft() || !owns(owner, student, enrollment)) {
			throw new NotFoundException("plan.not-found");
		}
		var same = enrollments.findByStudentAndCurriculumAndStatus(student, curriculum, EnrollmentStatus.ACTIVE);
		if (same.isPresent()) {
			if (!replace) {
				throw conflict(curriculum);
			}
			same.get().close(clock.instant());
			enrollments.flush();
		} else if (enrollments.countByStudentAndStatus(student, EnrollmentStatus.ACTIVE) >= MAX_ACTIVE_COURSES) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.limit", MAX_ACTIVE_COURSES);
		}
		enrollment.claim(student);
		return new SavedPlanResponse(id, saved.course(), saved.curriculum(), true);
	}

	Plan ownDraft(DraftOwner owner, UUID id) {
		var student = owner.userId() == null ? null : students.findByUser(users.getReferenceById(owner.userId())).orElse(null);
		return plans.findByPublicId(id)
				.filter(plan -> plan.getEnrollment().isDraft() && owns(owner, student, plan.getEnrollment()))
				.orElseThrow(() -> new NotFoundException("plan.not-found"));
	}

	private static boolean owns(DraftOwner owner, Student student, Enrollment draft) {
		if (draft.getStudent() != null) {
			return draft.getStudent().equals(student);
		}
		return owner.tokenHash() != null && owner.tokenHash().equals(draft.getDraftTokenHash());
	}

	public void replaceHistory(Long userId, UUID id, HistoryRequest request) {
		var plan = ownMainPlan(userId, id);
		var enrollment = plan.getEnrollment();
		var curriculum = enrollment.getCurriculum();
		var history = history(curriculum, request.doneOrEmpty(), request.activityHoursOrEmpty());
		rebuildHistory(enrollment, Semester.parse(enrollment.getEntryTerm()), calendar.planStart(enrollment), history);
		keepPendingAdjustments(plan, curriculum, history);
	}

	public void close(Long userId, UUID id) {
		var plan = ownPlan(userId, id);
		plan.getEnrollment().close(clock.instant());
	}

	// Ciclo do semestre, histórico e semana são do curso e se mexem pelo plano principal (spec C1, seção 4).
	Plan ownMainPlan(Long userId, UUID id) {
		var plan = ownPlan(userId, id);
		if (!plan.isMain()) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.scenario.cycle");
		}
		return plan;
	}

	Plan ownPlan(Long userId, UUID id) {
		var student = student(userId);
		return plans.findByPublicId(id)
				.filter(plan -> plan.getEnrollment().getStudent().equals(student) && plan.getEnrollment().isActive())
				.orElseThrow(() -> new NotFoundException("plan.not-found"));
	}

	private Student student(Long userId) {
		return students.findByUser(users.getReferenceById(userId))
				.orElseThrow(() -> new NotFoundException("student.not-found"));
	}

	private Curriculum curriculum(String course, String code) {
		var found = code == null || code.isBlank()
				? curricula.findFirstByCourse_SlugAndCurrentTrueAndRemovedAtIsNull(course)
				: curricula.findByCourse_SlugAndCode(course, code);
		return found.filter(c -> c.getRemovedAt() == null).orElseThrow(() -> new NotFoundException("course.not-found"));
	}

	private static Track track(Curriculum curriculum, String slug) {
		if (slug == null || slug.isBlank()) {
			return null;
		}
		return curriculum.findTrack(slug)
				.orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "plan.track.unknown"));
	}

	private static BusinessException conflict(Curriculum curriculum) {
		return BusinessException.conflict("plan.curriculum-exists", curriculum.getCourse().getName(), curriculum.getCode());
	}

	private record Done(CurriculumComponent item, Integer hours) {
	}

	private static Map<String, Done> history(Curriculum curriculum, List<String> done, Map<String, Integer> hours) {
		Map<String, CurriculumComponent> byCode = byCode(curriculum);
		var history = new LinkedHashMap<String, Done>();
		for (var code : done) {
			history.put(code, new Done(known(byCode, code), null));
		}
		hours.forEach((code, spent) -> {
			var item = known(byCode, code);
			if (!isActivity(item)) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.component.unknown", code);
			}
			history.put(code, new Done(item, spent));
		});
		return history;
	}

	private Map<String, Done> currentHistory(Enrollment enrollment, Curriculum curriculum) {
		Map<String, CurriculumComponent> byCode = byCode(curriculum);
		var history = new LinkedHashMap<String, Done>();
		for (var attempt : attempts.findByStudentTermEnrollment(enrollment)) {
			var item = known(byCode, attempt.getComponent().getCode());
			history.put(item.getComponent().getCode(), new Done(item, isActivity(item) ? attempt.getHours() : null));
		}
		return history;
	}

	private static Map<String, CurriculumComponent> byCode(Curriculum curriculum) {
		return curriculum.getComponents().stream()
				.collect(Collectors.toMap(item -> item.getComponent().getCode(), Function.identity(), (x, y) -> x));
	}

	private static CurriculumComponent known(Map<String, CurriculumComponent> byCode, String code) {
		var item = byCode.get(code);
		if (item == null) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.component.unknown", code);
		}
		return item;
	}

	// O passo a passo não diz quando cada cadeira foi feita: a obrigatória vai para o semestre sugerido,
	// contado do ingresso; o resto, para o último semestre terminado (spec A3, seção 4).
	// Troca só o histórico inicial: os semestres do ciclo ficam, e o histórico termina antes do primeiro deles (spec B1, seção 8).
	private void rebuildHistory(Enrollment enrollment, Semester entry, Semester next, Map<String, Done> requested) {
		var cycle = studentTerms.findByEnrollmentOrderByTerm(enrollment).stream().filter(calendar::isCycle).toList();
		if (cycle.isEmpty()) {
			studentTerms.deleteByEnrollment(enrollment);
		} else {
			studentTerms.deleteByEnrollmentExcept(enrollment, cycle.stream().map(StudentTerm::getId).toList());
		}
		var passedInCycle = cycle.stream().flatMap(t -> attempts.findByStudentTerm(t).stream())
				.filter(a -> a.getResult() == AttemptResult.PASSED || a.getResult() == AttemptResult.CREDITED)
				.map(a -> a.getComponent().getCode()).collect(Collectors.toSet());
		var history = new LinkedHashMap<>(requested);
		history.keySet().removeAll(passedInCycle);
		if (history.isEmpty()) {
			return;
		}
		if (!cycle.isEmpty()) {
			var firstCycle = Semester.parse(cycle.getFirst().getTerm());
			if (!firstCycle.isAfter(entry)) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "cycle.history.overlap", firstCycle.code());
			}
			if (next.isAfter(firstCycle)) {
				next = firstCycle;
			}
		}
		var lastFinished = next.plus(-1);
		boolean nothingFinished = entry.isAfter(lastFinished);
		var terms = new HashMap<Semester, StudentTerm>();
		for (var done : history.values()) {
			var term = nothingFinished ? entry : termOf(done.item(), entry, lastFinished);
			var studentTerm = terms.computeIfAbsent(term, t -> studentTerms.save(
					new StudentTerm(enrollment, t.code(), StudentTermStatus.COMPLETED, clock.instant())));
			var result = nothingFinished ? AttemptResult.CREDITED : AttemptResult.PASSED;
			attempts.save(new Attempt(studentTerm, done.item().getComponent(), result, done.hours(), AttemptSource.STUDENT));
		}
	}

	private static Semester termOf(CurriculumComponent item, Semester entry, Semester lastFinished) {
		if (!item.isMandatory() || item.getSuggestedTerm() == null || isActivity(item)) {
			return lastFinished;
		}
		var suggested = entry.plus(item.getSuggestedTerm() - 1);
		return suggested.isAfter(lastFinished) ? lastFinished : suggested;
	}

	private static boolean isActivity(CurriculumComponent item) {
		return Hibernate.unproxy(item.getComponent()) instanceof Activity;
	}

	private void keepPendingAdjustments(Plan plan, Curriculum curriculum, Map<String, Done> history) {
		var inCurriculum = curriculum.getComponents().stream().map(item -> item.getComponent().getCode())
				.collect(Collectors.toSet());
		List<PlanAdjustment> stale = adjustments.findByPlan(plan).stream()
				.filter(adjustment -> {
					var code = adjustment.getComponent().getCode();
					return history.containsKey(code) || !inCurriculum.contains(code);
				})
				.toList();
		adjustments.deleteAll(stale);
	}
}
