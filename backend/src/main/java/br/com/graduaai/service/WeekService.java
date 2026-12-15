package br.com.graduaai.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.WeekResponse;
import br.com.graduaai.model.Attempt;
import br.com.graduaai.model.ClassMeeting;
import br.com.graduaai.model.Institution;
import br.com.graduaai.model.StudentTerm;
import br.com.graduaai.model.StudentTermStatus;
import br.com.graduaai.repository.AttemptRepository;
import br.com.graduaai.repository.ClassMeetingRepository;
import br.com.graduaai.repository.StudentTermRepository;
import br.com.graduaai.service.support.Semester;
import lombok.RequiredArgsConstructor;

// Minha semana (spec B2): as aulas do semestre em curso e os choques entre elas.
@Service
@Transactional
@RequiredArgsConstructor
public class WeekService {
	private final PlanSaveService planSave;
	private final PlanService plans;
	private final TermCalendar calendar;
	private final StudentTermRepository studentTerms;
	private final AttemptRepository attempts;
	private final ClassMeetingRepository meetings;

	@Transactional(readOnly = true)
	public WeekResponse week(Long userId, UUID id) {
		var plan = planSave.ownPlan(userId, id);
		var enrollment = plan.getEnrollment();
		var institution = enrollment.getCurriculum().getCourse().getInstitution();
		var running = studentTerms.findByEnrollmentOrderByTerm(enrollment).stream()
				.filter(t -> t.getStatus() == StudentTermStatus.IN_PROGRESS && calendar.isCycle(t))
				.filter(t -> !calendar.today().isAfter(calendar.period(institution, Semester.parse(t.getTerm())).endsOn()))
				.findFirst();
		if (running.isPresent()) {
			return running(running.get(), institution);
		}
		var cycle = plans.cycle(enrollment);
		if ("enroll".equals(cycle.pending())) {
			var current = cycle.current();
			return new WeekResponse("enroll", current.term(), current.startsOn(), current.endsOn(), current.approximate(),
					List.of(), List.of());
		}
		var next = plans.detail(plan).plan().terms().stream().findFirst();
		var term = next.map(t -> t.label()).orElse(calendar.planStart(enrollment).code());
		var period = calendar.period(institution, Semester.parse(term));
		var courses = next.map(t -> t.components().stream()
				.map(c -> new WeekResponse.WeekCourse(c.code(), c.name(), c.workloadHours(), null, List.<WeekResponse.Meeting>of()))
				.toList()).orElse(List.of());
		return new WeekResponse("preview", term, period.startsOn(), period.endsOn(), period.approximate(), courses, List.of());
	}

	private WeekResponse running(StudentTerm term, Institution institution) {
		var period = calendar.period(institution, Semester.parse(term.getTerm()));
		var taken = attempts.findByStudentTerm(term);
		var byAttempt = meetings.findByAttemptInOrderByWeekdayAscStartsAtAsc(taken).stream()
				.collect(Collectors.groupingBy(m -> m.getAttempt().getId()));
		var courses = taken.stream()
				.sorted(Comparator.comparing((Attempt a) -> a.getComponent().getName()))
				.map(a -> new WeekResponse.WeekCourse(a.getComponent().getCode(), a.getComponent().getName(),
						a.getComponent().getWorkloadHours(), a.getTeacher(),
						byAttempt.getOrDefault(a.getId(), List.of()).stream().map(WeekService::meeting).toList()))
				.toList();
		return new WeekResponse("week", term.getTerm(), period.startsOn(), period.endsOn(), period.approximate(), courses,
				clashes(courses));
	}

	private static WeekResponse.Meeting meeting(ClassMeeting m) {
		return new WeekResponse.Meeting(m.getWeekday(), m.getStartsAt().toString(), m.getEndsAt().toString(), m.getRoom());
	}

	// Duas aulas no mesmo dia se chocam quando uma começa antes de a outra terminar.
	static List<WeekResponse.Clash> clashes(List<WeekResponse.WeekCourse> courses) {
		var all = new ArrayList<String[]>();
		courses.forEach(c -> c.meetings().forEach(m -> all.add(new String[] { c.code(), String.valueOf(m.weekday()),
				m.startsAt(), m.endsAt() })));
		var found = new ArrayList<WeekResponse.Clash>();
		for (int i = 0; i < all.size(); i++) {
			for (int j = i + 1; j < all.size(); j++) {
				var a = all.get(i);
				var b = all.get(j);
				if (!a[1].equals(b[1]) || a[0].equals(b[0]) || a[2].compareTo(b[3]) >= 0 || b[2].compareTo(a[3]) >= 0) {
					continue;
				}
				var start = a[2].compareTo(b[2]) > 0 ? a[2] : b[2];
				var end = a[3].compareTo(b[3]) < 0 ? a[3] : b[3];
				found.add(new WeekResponse.Clash(Integer.parseInt(a[1]), start, end, List.of(a[0], b[0])));
			}
		}
		return found;
	}
}
