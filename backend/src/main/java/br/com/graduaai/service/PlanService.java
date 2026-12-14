package br.com.graduaai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.PlanDetailResponse;
import br.com.graduaai.dto.PlanPreferencesRequest;
import br.com.graduaai.dto.PlanSummaryResponse;
import br.com.graduaai.dto.PlanView;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.Activity;
import br.com.graduaai.model.AttemptResult;
import br.com.graduaai.model.EnrollmentStatus;
import br.com.graduaai.model.Plan;
import br.com.graduaai.model.PlanKind;
import br.com.graduaai.model.Track;
import br.com.graduaai.repository.AttemptRepository;
import br.com.graduaai.repository.EnrollmentRepository;
import br.com.graduaai.repository.PlanRepository;
import br.com.graduaai.repository.StudentRepository;
import br.com.graduaai.repository.UserRepository;
import br.com.graduaai.service.support.PlanOptions;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class PlanService {
	private static final Set<AttemptResult> COMPLETED = Set.of(AttemptResult.PASSED, AttemptResult.CREDITED);

	private final UserRepository users;
	private final StudentRepository students;
	private final EnrollmentRepository enrollments;
	private final PlanRepository plans;
	private final AttemptRepository attempts;
	private final PlanSaveService planSave;
	private final CurriculumService curricula;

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
	public PlanDetailResponse get(Long userId, UUID id) {
		return detail(planSave.ownPlan(userId, id));
	}

	public PlanDetailResponse choose(Long userId, UUID id, PlanPreferencesRequest request) {
		var plan = planSave.ownPlan(userId, id);
		var curriculum = plan.getEnrollment().getCurriculum();
		Track track = request.track() == null || request.track().isBlank() ? null
				: curriculum.findTrack(request.track())
						.orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "plan.track.unknown"));
		plan.choose(track, request.maxHours(), request.maxCourses() == null ? null : request.maxCourses().shortValue());
		return detail(plan);
	}

	PlanDetailResponse detail(Plan plan) {
		var enrollment = plan.getEnrollment();
		var curriculum = enrollment.getCurriculum();
		var course = curriculum.getCourse();
		var done = new ArrayList<String>();
		Map<String, Integer> hours = new HashMap<>();
		for (var attempt : attempts.findByStudentTermEnrollment(enrollment)) {
			if (!COMPLETED.contains(attempt.getResult())) {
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
		var track = plan.getTrack() == null ? null : plan.getTrack().getSlug();
		Integer maxHours = plan.getMaxHoursPerTerm();
		Integer maxCourses = plan.getMaxComponentsPerTerm() == null ? null : plan.getMaxComponentsPerTerm().intValue();
		PlanView view = curricula.plan(curriculum, done, hours, track,
				new PlanOptions(maxHours == null ? 0 : maxHours, maxCourses, Set.of(), Set.of()));

		return new PlanDetailResponse(plan.getPublicId(), course.getCampus().getInstitution().getAcronym(),
				course.getSlug(), course.getName(), curriculum.getCode(), enrollment.getEntryTerm(), done, hours,
				track, maxHours, maxCourses, view);
	}
}
