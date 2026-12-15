package br.com.graduaai.service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.AdjustmentRequest;
import br.com.graduaai.dto.AdjustmentResponse;
import br.com.graduaai.dto.CycleResponse;
import br.com.graduaai.dto.PlanDetailResponse;
import br.com.graduaai.dto.PlanPreferencesRequest;
import br.com.graduaai.dto.PlanSummaryResponse;
import br.com.graduaai.dto.PlanView;
import br.com.graduaai.dto.ScenarioRequest;
import br.com.graduaai.dto.ScenarioSummaryResponse;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.Activity;
import br.com.graduaai.model.AdjustmentKind;
import br.com.graduaai.model.AttemptResult;
import br.com.graduaai.model.Enrollment;
import br.com.graduaai.model.EnrollmentStatus;
import br.com.graduaai.model.Plan;
import br.com.graduaai.model.PlanAdjustment;
import br.com.graduaai.model.PlanKind;
import br.com.graduaai.model.StudentTermStatus;
import br.com.graduaai.model.Track;
import br.com.graduaai.repository.AttemptRepository;
import br.com.graduaai.repository.EnrollmentRepository;
import br.com.graduaai.repository.PlanAdjustmentRepository;
import br.com.graduaai.repository.PlanRepository;
import br.com.graduaai.repository.StudentRepository;
import br.com.graduaai.repository.StudentTermRepository;
import br.com.graduaai.repository.UserRepository;
import br.com.graduaai.service.support.DraftOwner;
import br.com.graduaai.service.support.PlanOptions;
import br.com.graduaai.service.support.Semester;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class PlanService {
	static final int MAX_SCENARIOS = 5;
	private static final DateTimeFormatter DAY_MONTH = DateTimeFormatter.ofPattern("dd/MM");
	private static final Set<AttemptResult> COMPLETED = Set.of(AttemptResult.PASSED, AttemptResult.CREDITED);
	private static final Map<String, AdjustmentKind> KINDS = Map.of(
			"pin", AdjustmentKind.PIN, "defer", AdjustmentKind.DEFER, "drop", AdjustmentKind.DROP);
	static final int REMINDER_DAYS = 14;
	private static final Map<AttemptResult, String> RESULT_NAMES = Map.of(AttemptResult.PASSED, "passed",
			AttemptResult.FAILED, "failed", AttemptResult.WITHDRAWN, "withdrawn", AttemptResult.CREDITED, "credited");
	private static final Map<StudentTermStatus, String> STATUS_NAMES = Map.of(StudentTermStatus.IN_PROGRESS, "in_progress",
			StudentTermStatus.COMPLETED, "completed", StudentTermStatus.LOCKED, "locked");
	private static final Map<AdjustmentKind, String> KIND_NAMES = Map.of(
			AdjustmentKind.PIN, "pin", AdjustmentKind.DEFER, "defer", AdjustmentKind.DROP, "drop");

	private final UserRepository users;
	private final StudentRepository students;
	private final EnrollmentRepository enrollments;
	private final PlanRepository plans;
	private final AttemptRepository attempts;
	private final PlanSaveService planSave;
	private final CurriculumService curricula;
	private final PlanAdjustmentRepository adjustments;
	private final TermCalendar calendar;
	private final StudentTermRepository studentTerms;

	@Transactional(readOnly = true)
	public List<PlanSummaryResponse> list(Long userId) {
		var student = students.findByUser(users.getReferenceById(userId))
				.orElseThrow(() -> new NotFoundException("student.not-found"));
		var summaries = new ArrayList<PlanSummaryResponse>();
		for (var enrollment : enrollments.findByStudentAndStatusOrderByCreatedAtDesc(student, EnrollmentStatus.ACTIVE)) {
			plans.findByEnrollmentAndKind(enrollment, PlanKind.MAIN).map(this::detail).ifPresent(detail -> {
				var total = detail.plan().progress().total();
				int percent = total.requiredHours() == 0 ? 0 : total.countedHours() * 100 / total.requiredHours();
				summaries.add(new PlanSummaryResponse(detail.id(), detail.institution(), detail.course(),
						detail.courseName(), detail.curriculum(), percent, detail.plan().graduation()));
			});
		}
		return summaries;
	}

	@Transactional(readOnly = true)
	public PlanDetailResponse draft(DraftOwner owner, UUID id) {
		return detail(planSave.ownDraft(owner, id));
	}

	@Transactional(readOnly = true)
	public PlanDetailResponse get(Long userId, UUID id) {
		return detail(planSave.ownPlan(userId, id));
	}

	// E se? (spec C1, seção 4): copia do plano aberto as preferências e os ajustes.
	public PlanDetailResponse createScenario(Long userId, UUID id, ScenarioRequest request) {
		var source = planSave.ownPlan(userId, id);
		var enrollment = source.getEnrollment();
		var existing = plans.findByEnrollmentAndKindOrderByCreatedAt(enrollment, PlanKind.SCENARIO);
		if (existing.size() >= MAX_SCENARIOS) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.scenario.limit", MAX_SCENARIOS);
		}
		var name = request == null || request.name() == null || request.name().isBlank()
				? defaultName(existing) : request.name().strip();
		var scenario = plans.save(Plan.scenario(source, name));
		for (var adjustment : adjustments.findByPlan(source)) {
			adjustments.save(new PlanAdjustment(scenario, adjustment.getComponent(), adjustment.getKind(), adjustment.getTerm()));
		}
		return detail(scenario);
	}

	@Transactional(readOnly = true)
	public List<ScenarioSummaryResponse> scenarios(Long userId, UUID id) {
		var enrollment = planSave.ownPlan(userId, id).getEnrollment();
		return plans.findByEnrollmentAndKindOrderByCreatedAt(enrollment, PlanKind.SCENARIO).stream()
				.map(s -> new ScenarioSummaryResponse(s.getPublicId(), s.getName(), detail(s).plan().graduation(), s.getCreatedAt()))
				.toList();
	}

	public void discardScenario(Long userId, UUID id) {
		var plan = planSave.ownPlan(userId, id);
		if (plan.isMain()) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.scenario.main");
		}
		plans.delete(plan);
	}

	// O principal vira "Plano anterior (dd/mm)" e o cenário toma o lugar dele, sem dois principais no meio.
	public PlanDetailResponse adopt(Long userId, UUID id) {
		var scenario = planSave.ownPlan(userId, id);
		if (scenario.isMain()) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.scenario.main");
		}
		plans.findByEnrollmentAndKind(scenario.getEnrollment(), PlanKind.MAIN).ifPresent(main -> {
			main.becomeScenario("Plano anterior (" + calendar.today().format(DAY_MONTH) + ")");
			plans.flush();
		});
		scenario.becomeMain();
		plans.flush();
		return detail(scenario);
	}

	// "Cenário N" com o menor N livre.
	private static String defaultName(List<Plan> existing) {
		var taken = existing.stream().map(Plan::getName).collect(Collectors.toSet());
		int n = 1;
		while (taken.contains("Cenário " + n)) {
			n++;
		}
		return "Cenário " + n;
	}

	public PlanDetailResponse choose(Long userId, UUID id, PlanPreferencesRequest request) {
		var plan = planSave.ownPlan(userId, id);
		if (request.name() != null) {
			if (plan.isMain()) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.scenario.main");
			}
			if (request.name().isBlank()) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.scenario.name");
			}
			plan.rename(request.name().strip());
			return detail(plan);
		}
		var curriculum = plan.getEnrollment().getCurriculum();
		Track track = request.track() == null || request.track().isBlank() ? null
				: curriculum.findTrack(request.track())
						.orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "plan.track.unknown"));
		plan.choose(track, request.maxHours(), request.maxCourses() == null ? null : request.maxCourses().shortValue());
		return detail(plan);
	}

	public PlanDetailResponse adjust(Long userId, UUID id, String code, AdjustmentRequest request) {
		var plan = planSave.ownPlan(userId, id);
		var curriculum = plan.getEnrollment().getCurriculum();
		var item = curriculum.getComponents().stream()
				.filter(c -> c.getComponent().getCode().equals(code) && c.getComponent().isScheduledInTerms())
				.findFirst()
				.orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "plan.component.unknown", code));
		var history = history(plan.getEnrollment());
		if (history.done().contains(code)) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.adjustment.done");
		}
		var kind = KINDS.get(request.kind());
		if (kind == AdjustmentKind.DROP && item.isMandatory()) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.adjustment.mandatory");
		}
		if (kind != AdjustmentKind.DROP) {
			if (request.term() == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.adjustment.term-required");
			}
			var start = calendar.planStart(plan.getEnrollment());
			if (start.isAfter(Semester.parse(request.term()))) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "plan.adjustment.past", start.code());
			}
		}
		adjustments.findByPlanAndComponent_Code(plan, code).ifPresentOrElse(
				adjustment -> adjustment.change(kind, request.term()),
				() -> adjustments.save(new PlanAdjustment(plan, item.getComponent(), kind, request.term())));
		return detail(plan);
	}

	public PlanDetailResponse undo(Long userId, UUID id, String code) {
		var plan = planSave.ownPlan(userId, id);
		var adjustment = adjustments.findByPlanAndComponent_Code(plan, code)
				.orElseThrow(() -> new NotFoundException("plan.adjustment.not-found"));
		adjustments.delete(adjustment);
		adjustments.flush();
		return detail(plan);
	}

	private record History(List<String> done, Map<String, Integer> hours, List<String> ongoing) {
	}

	private History history(Enrollment enrollment) {
		var done = new ArrayList<String>();
		var ongoing = new ArrayList<String>();
		Map<String, Integer> hours = new HashMap<>();
		for (var attempt : attempts.findByStudentTermEnrollment(enrollment)) {
			if (attempt.getResult() == null && attempt.getStudentTerm().getStatus() == StudentTermStatus.IN_PROGRESS
					&& !(Hibernate.unproxy(attempt.getComponent()) instanceof Activity)) {
				ongoing.add(attempt.getComponent().getCode());
			}
			if (attempt.getResult() == null || !COMPLETED.contains(attempt.getResult())) {
				continue;
			}
			var component = Hibernate.unproxy(attempt.getComponent());
			if (component instanceof Activity activity) {
				hours.merge(activity.getCode(),
						attempt.getHours() == null ? activity.getWorkloadHours() : attempt.getHours(), Integer::sum);
			} else {
				done.add(attempt.getComponent().getCode());
			}
		}
		done.sort(null);
		ongoing.sort(null);
		return new History(done, hours, ongoing);
	}

	// O planejador conta semestres a partir do próximo (1, 2, ...); o ajuste guarda o semestre absoluto.
	PlanDetailResponse detail(Plan plan) {
		var enrollment = plan.getEnrollment();
		var curriculum = enrollment.getCurriculum();
		var course = curriculum.getCourse();
		var history = history(enrollment);
		var start = calendar.planStart(enrollment);
		var added = new HashSet<String>();
		var deferred = new HashSet<String>();
		var dropped = new HashSet<String>();
		var listed = new ArrayList<AdjustmentResponse>();
		for (var adjustment : adjustments.findByPlan(plan)) {
			var code = adjustment.getComponent().getCode();
			var term = adjustment.getTerm() == null ? null : Semester.parse(adjustment.getTerm());
			boolean expired = term != null && start.isAfter(term);
			listed.add(new AdjustmentResponse(code, KIND_NAMES.get(adjustment.getKind()), adjustment.getTerm(), expired));
			if (expired) {
				continue;
			}
			switch (adjustment.getKind()) {
				case PIN -> added.add(code + "-" + (distance(start, term) + 1));
				case DEFER -> {
					for (int n = 1; n <= distance(start, term); n++) {
						deferred.add(code + "-" + n);
					}
				}
				case DROP -> dropped.add(code);
			}
		}
		listed.sort(Comparator.comparing(AdjustmentResponse::code));

		var track = plan.getTrack() == null ? null : plan.getTrack().getSlug();
		Integer maxHours = plan.getMaxHoursPerTerm();
		Integer maxCourses = plan.getMaxComponentsPerTerm() == null ? null : plan.getMaxComponentsPerTerm().intValue();
		PlanView view = curricula.plan(curriculum, history.done(), history.hours(), history.ongoing(), track,
				new PlanOptions(maxHours == null ? 0 : maxHours, maxCourses, deferred, added, dropped), start);

		var mainId = plan.isMain() ? plan.getPublicId()
				: plans.findByEnrollmentAndKind(enrollment, PlanKind.MAIN).map(Plan::getPublicId).orElse(null);
		return new PlanDetailResponse(plan.getPublicId(), plan.isMain() ? "main" : "scenario", plan.getName(), mainId,
				course.getCampus().getInstitution().getAcronym(),
				course.getCampus().getInstitution().getSlug(),
				course.getSlug(), course.getName(), curriculum.getCode(), enrollment.getEntryTerm(), history.done(),
				history.hours(), track, maxHours, maxCourses, listed, view,
				plan.isMain() ? cycle(enrollment) : withoutPending(cycle(enrollment)));
	}

	// Passo pendente: "Como foi?" do semestre em curso a 14 dias do fim (mesmo depois dele); senão, a matrícula do atual a 14 dias do início.
	CycleResponse cycle(Enrollment enrollment) {
		var institution = enrollment.getCurriculum().getCourse().getInstitution();
		var today = calendar.today();
		var current = calendar.current(institution);
		var byTerm = new HashMap<String, List<CycleResponse.Course>>();
		for (var attempt : attempts.findByStudentTermEnrollment(enrollment)) {
			var component = attempt.getComponent();
			byTerm.computeIfAbsent(attempt.getStudentTerm().getTerm(), t -> new ArrayList<>()).add(new CycleResponse.Course(
					component.getCode(), component.getName(),
					attempt.getResult() == null ? null : RESULT_NAMES.get(attempt.getResult()), attempt.getHours()));
		}
		var terms = new ArrayList<CycleResponse.Term>();
		String pending = null;
		String pendingTerm = null;
		for (var term : studentTerms.findByEnrollmentOrderByTerm(enrollment)) {
			if (!calendar.isCycle(term)) {
				continue;
			}
			var period = calendar.period(institution, Semester.parse(term.getTerm()));
			var components = byTerm.getOrDefault(term.getTerm(), List.of()).stream()
					.sorted(Comparator.comparing(CycleResponse.Course::name)).toList();
			terms.add(new CycleResponse.Term(term.getTerm(), STATUS_NAMES.get(term.getStatus()), period.startsOn(),
					period.endsOn(), period.approximate(), components));
			if (pending == null && term.getStatus() == StudentTermStatus.IN_PROGRESS
					&& !today.isBefore(period.endsOn().minusDays(REMINDER_DAYS))) {
				pending = "results";
				pendingTerm = term.getTerm();
			}
		}
		boolean started = terms.stream().anyMatch(t -> t.term().equals(current.term().code()));
		if (pending == null && !started && !today.isBefore(current.startsOn().minusDays(REMINDER_DAYS))) {
			pending = "enroll";
			pendingTerm = current.term().code();
		}
		return new CycleResponse(new CycleResponse.Period(current.term().code(), current.startsOn(), current.endsOn(),
				current.approximate()), pending, pendingTerm, terms);
	}

	// No cenário o ciclo aparece, mas a pendência é do principal.
	private static CycleResponse withoutPending(CycleResponse cycle) {
		return new CycleResponse(cycle.current(), null, null, cycle.terms());
	}

	private static int distance(Semester from, Semester to) {
		return (to.year() - from.year()) * 2 + to.half() - from.half();
	}
}
