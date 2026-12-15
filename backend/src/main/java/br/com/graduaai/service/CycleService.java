package br.com.graduaai.service;

import java.time.Clock;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.PlanDetailResponse;
import br.com.graduaai.dto.TermEnrollmentRequest;
import br.com.graduaai.exception.BusinessException;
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

	public PlanDetailResponse enroll(Long userId, UUID id, String term, TermEnrollmentRequest request) {
		var plan = planSave.ownPlan(userId, id);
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
		attempts.deleteAll(attempts.findByStudentTerm(studentTerm).stream().filter(a -> a.getResult() == null).toList());
		attempts.flush();
		if (request.skipped()) {
			studentTerm.lock(clock.instant());
		} else {
			studentTerm.start();
			components.forEach(item -> attempts.save(new Attempt(studentTerm, item.getComponent(), null, null, AttemptSource.CYCLE)));
		}
		attempts.flush();
		return plans.detail(plan);
	}
}
