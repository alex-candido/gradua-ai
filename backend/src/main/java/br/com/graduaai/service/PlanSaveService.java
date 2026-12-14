package br.com.graduaai.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.HistoryRequest;
import br.com.graduaai.dto.SavePlanRequest;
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
import br.com.graduaai.model.PlanKind;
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
import br.com.graduaai.service.support.Semester;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class PlanSaveService {
	static final int MAX_ACTIVE_COURSES = 3;

	private final UserRepository users;
	private final StudentRepository students;
	private final CurriculumRepository curricula;
	private final EnrollmentRepository enrollments;
	private final StudentTermRepository studentTerms;
	private final AttemptRepository attempts;
	private final PlanRepository plans;
	private final PlanAdjustmentRepository adjustments;
	private final Clock clock;

	public SavedPlanResponse save(Long userId, UUID id, SavePlanRequest request, boolean replace) {
		var student = student(userId);
		var curriculum = curriculum(request);
		var next = Semester.after(LocalDate.now(clock));
		var entry = Semester.parse(request.entry());
		if (entry.isAfter(next)) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.entry.future", next.code());
		}
		var track = track(curriculum, request.track());
		var history = history(curriculum, request.doneOrEmpty(), request.activityHoursOrEmpty());

		var existing = plans.findByPublicId(id);
		Plan plan;
		boolean created = false;
		if (existing.isPresent()) {
			plan = existing.get();
			if (!plan.getEnrollment().getStudent().equals(student) || !plan.getEnrollment().isActive()) {
				throw BusinessException.conflict("plan.id-taken");
			}
			freeCurriculum(student, curriculum, plan.getEnrollment(), replace);
			plan.getEnrollment().moveTo(curriculum, request.entry());
		} else {
			var same = enrollments.findByStudentAndCurriculumAndStatus(student, curriculum, EnrollmentStatus.ACTIVE);
			if (same.isPresent()) {
				if (!replace) {
					throw conflict(curriculum);
				}
				plan = mainPlanOf(same.get());
				plan.getEnrollment().moveTo(curriculum, request.entry());
			} else {
				long active = enrollments.countByStudentAndStatus(student, EnrollmentStatus.ACTIVE);
				if (active >= MAX_ACTIVE_COURSES) {
					throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.limit", MAX_ACTIVE_COURSES);
				}
				var enrollment = enrollments.save(new Enrollment(student, curriculum, request.entry()));
				plan = plans.save(Plan.main(id, enrollment));
				created = true;
			}
		}

		plan.choose(track, request.maxHours(), request.maxCourses() == null ? null : request.maxCourses().shortValue());
		rebuildHistory(plan.getEnrollment(), entry, next, history);
		keepPendingAdjustments(plan, curriculum, history);

		return new SavedPlanResponse(plan.getPublicId(), curriculum.getCourse().getSlug(), curriculum.getCode(), created);
	}

	public void replaceHistory(Long userId, UUID id, HistoryRequest request) {
		var plan = ownPlan(userId, id);
		var enrollment = plan.getEnrollment();
		var curriculum = enrollment.getCurriculum();
		var history = history(curriculum, request.doneOrEmpty(), request.activityHoursOrEmpty());
		rebuildHistory(enrollment, Semester.parse(enrollment.getEntryTerm()), Semester.after(LocalDate.now(clock)), history);
		keepPendingAdjustments(plan, curriculum, history);
	}

	public void close(Long userId, UUID id) {
		var plan = ownPlan(userId, id);
		plan.getEnrollment().close(clock.instant());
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

	private Curriculum curriculum(SavePlanRequest request) {
		var found = request.curriculum() == null || request.curriculum().isBlank()
				? curricula.findFirstByCourse_SlugAndCurrentTrueAndRemovedAtIsNull(request.course())
				: curricula.findByCourse_SlugAndCode(request.course(), request.curriculum());
		return found.filter(c -> c.getRemovedAt() == null).orElseThrow(() -> new NotFoundException("course.not-found"));
	}

	private static Track track(Curriculum curriculum, String slug) {
		if (slug == null || slug.isBlank()) {
			return null;
		}
		return curriculum.findTrack(slug)
				.orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "plan.track.unknown"));
	}

	private void freeCurriculum(Student student, Curriculum curriculum, Enrollment own, boolean replace) {
		var other = enrollments.findByStudentAndCurriculumAndStatus(student, curriculum, EnrollmentStatus.ACTIVE)
				.filter(enrollment -> !enrollment.equals(own));
		if (other.isEmpty()) {
			return;
		}
		if (!replace) {
			throw conflict(curriculum);
		}
		other.get().close(clock.instant());
		enrollments.flush();
	}

	private Plan mainPlanOf(Enrollment enrollment) {
		return plans.findByEnrollmentAndKind(enrollment, PlanKind.MAIN)
				.orElseGet(() -> plans.save(Plan.main(UUID.randomUUID(), enrollment)));
	}

	private static BusinessException conflict(Curriculum curriculum) {
		return BusinessException.conflict("plan.curriculum-exists", curriculum.getCourse().getName(), curriculum.getCode());
	}

	private record Done(CurriculumComponent item, Integer hours) {
	}

	private static Map<String, Done> history(Curriculum curriculum, List<String> done, Map<String, Integer> hours) {
		Map<String, CurriculumComponent> byCode = curriculum.getComponents().stream()
				.collect(Collectors.toMap(item -> item.getComponent().getCode(), Function.identity(), (a, b) -> a));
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

	private static CurriculumComponent known(Map<String, CurriculumComponent> byCode, String code) {
		var item = byCode.get(code);
		if (item == null) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.component.unknown", code);
		}
		return item;
	}

	// O passo a passo não diz quando cada cadeira foi feita: a obrigatória vai para o semestre sugerido,
	// contado do ingresso; o resto, para o último semestre terminado (spec A3, seção 4).
	private void rebuildHistory(Enrollment enrollment, Semester entry, Semester next, Map<String, Done> history) {
		studentTerms.deleteByEnrollment(enrollment);
		if (history.isEmpty()) {
			return;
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
