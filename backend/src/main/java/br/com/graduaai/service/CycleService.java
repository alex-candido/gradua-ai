package br.com.graduaai.service;

import java.time.Clock;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.PlanDetailResponse;
import br.com.graduaai.dto.TermEnrollmentRequest;
import br.com.graduaai.dto.TermResultsRequest;
import br.com.graduaai.dto.TermResultsResponse;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.model.Activity;
import br.com.graduaai.model.Attempt;
import br.com.graduaai.model.AttemptResult;
import br.com.graduaai.model.AttemptSource;
import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.StudentTerm;
import br.com.graduaai.model.StudentTermStatus;
import br.com.graduaai.repository.AttemptRepository;
import br.com.graduaai.repository.StudentTermRepository;
import lombok.RequiredArgsConstructor;

// O ciclo do semestre: matrícula no início e "Como foi?" no fim (spec B1, seções 5 e 6).
@Service
@Transactional
@RequiredArgsConstructor
public class CycleService {
	private final PlanSaveService planSave;
	private final PlanService plans;
	private final TermCalendar calendar;
	private final StudentTermRepository studentTerms;
	private final AttemptRepository attempts;
	private final Clock clock;

	private static final Map<String, AttemptResult> RESULTS = Map.of("passed", AttemptResult.PASSED,
			"failed", AttemptResult.FAILED, "withdrawn", AttemptResult.WITHDRAWN);

	public PlanDetailResponse enroll(Long userId, UUID id, String term, TermEnrollmentRequest request) {
		var plan = planSave.ownMainPlan(userId, id);
		var enrollment = plan.getEnrollment();
		var curriculum = enrollment.getCurriculum();
		var current = calendar.current(curriculum.getCourse().getInstitution()).term().code();
		if (!current.equals(term)) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "cycle.enroll.not-current", current);
		}
		var done = attempts.findByStudentTermEnrollment(enrollment).stream()
				.filter(a -> a.getResult() == AttemptResult.PASSED || a.getResult() == AttemptResult.CREDITED)
				.map(a -> a.getComponent().getCode()).toList();
		var components = new LinkedHashSet<CurriculumComponent>();
		for (var code : request.skipped() ? List.<String>of() : request.codesOrEmpty()) {
			var item = curriculum.getComponents().stream().filter(c -> c.getComponent().getCode().equals(code)).findFirst()
					.orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "plan.component.unknown", code));
			if (done.contains(code)) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "cycle.component.done", code);
			}
			components.add(item);
		}
		var studentTerm = studentTerms.findByEnrollmentOrderByTerm(enrollment).stream()
				.filter(t -> t.getTerm().equals(term)).findFirst()
				.orElseGet(() -> studentTerms.save(new StudentTerm(enrollment, term, StudentTermStatus.IN_PROGRESS, null)));
		if (studentTerm.getStatus() == StudentTermStatus.COMPLETED && calendar.isCycle(studentTerm)) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "cycle.enroll.closed", term);
		}
		// Corrigir mantém as tentativas das cadeiras que ficaram (com as aulas e o professor) e apaga só as que saíram.
		var wanted = components.stream().map(c -> c.getComponent().getCode()).collect(Collectors.toSet());
		var open = attempts.findByStudentTerm(studentTerm).stream().filter(a -> a.getResult() == null).toList();
		attempts.deleteAll(open.stream().filter(a -> !wanted.contains(a.getComponent().getCode())).toList());
		attempts.flush();
		var kept = open.stream().map(a -> a.getComponent().getCode()).filter(wanted::contains).collect(Collectors.toSet());
		if (request.skipped()) {
			studentTerm.lock(clock.instant());
		} else {
			studentTerm.start();
			components.stream().filter(item -> !kept.contains(item.getComponent().getCode()))
					.forEach(item -> attempts.save(new Attempt(studentTerm, item.getComponent(), null, null, AttemptSource.CYCLE)));
		}
		attempts.flush();
		return plans.detail(plan);
	}

	public TermResultsResponse results(Long userId, UUID id, String term, TermResultsRequest request) {
		var plan = planSave.ownMainPlan(userId, id);
		var enrollment = plan.getEnrollment();
		var studentTerm = studentTerms.findByEnrollmentOrderByTerm(enrollment).stream()
				.filter(t -> t.getTerm().equals(term) && t.getStatus() != StudentTermStatus.LOCKED && calendar.isCycle(t))
				.findFirst()
				.orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "cycle.results.not-started", term));
		var taken = attempts.findByStudentTerm(studentTerm).stream().filter(a -> a.getSource() == AttemptSource.CYCLE).toList();
		var given = request.resultsOrEmpty();
		for (var code : given.keySet()) {
			if (taken.stream().noneMatch(a -> a.getComponent().getCode().equals(code))) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "cycle.results.unknown", code);
			}
		}
		var before = plans.detail(plan).plan().graduation();
		for (var attempt : taken) {
			var code = attempt.getComponent().getCode();
			var answer = given.get(code);
			var result = answer == null ? null : RESULTS.get(answer);
			if (result == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "cycle.results.missing", code);
			}
			Integer hours = request.activityHoursOrEmpty().get(code);
			boolean activity = Hibernate.unproxy(attempt.getComponent()) instanceof Activity;
			attempt.record(result, activity && hours != null && hours > 0 ? hours : null);
		}
		studentTerm.complete(clock.instant());
		attempts.flush();
		var after = plans.detail(plan);
		return new TermResultsResponse(before, after.plan().graduation(), after);
	}
}
