package br.com.graduaai.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.WeekCourseRequest;
import br.com.graduaai.dto.WeekRequest;
import br.com.graduaai.dto.WeekResponse;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.model.Attempt;
import br.com.graduaai.model.ClassMeeting;
import br.com.graduaai.model.Enrollment;
import br.com.graduaai.model.Institution;
import br.com.graduaai.model.StudentTerm;
import br.com.graduaai.model.StudentTermStatus;
import br.com.graduaai.repository.AttemptRepository;
import br.com.graduaai.repository.ClassMeetingRepository;
import br.com.graduaai.repository.StudentTermRepository;
import br.com.graduaai.service.support.IcsWriter;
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
	private final Clock clock;

	private static final int MAX_MEETINGS = 12;

	@Transactional(readOnly = true)
	public WeekResponse week(Long userId, UUID id) {
		var plan = planSave.ownMainPlan(userId, id);
		var enrollment = plan.getEnrollment();
		var institution = enrollment.getCurriculum().getCourse().getInstitution();
		var running = runningTerm(enrollment, institution);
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

	// O semestre em curso que ainda não terminou.
	private Optional<StudentTerm> runningTerm(Enrollment enrollment, Institution institution) {
		return studentTerms.findByEnrollmentOrderByTerm(enrollment).stream()
				.filter(t -> t.getStatus() == StudentTermStatus.IN_PROGRESS && calendar.isCycle(t))
				.filter(t -> !calendar.today().isAfter(calendar.period(institution, Semester.parse(t.getTerm())).endsOn()))
				.findFirst();
	}

	private WeekResponse running(StudentTerm term, Institution institution) {
		var period = calendar.period(institution, Semester.parse(term.getTerm()));
		var taken = attempts.findByStudentTerm(term).stream().filter(a -> a.getResult() == null).toList();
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

	public WeekResponse save(Long userId, UUID id, String code, WeekCourseRequest request) {
		var running = running(userId, id);
		var attempt = running.taken().stream().filter(a -> a.getComponent().getCode().equals(code)).findFirst()
				.orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "week.course.unknown", code));
		replace(attempt, request);
		return running(running.term(), running.institution());
	}

	// Casa só as cadeiras do semestre em curso; as outras ficam de fora sem erro.
	public WeekResponse saveAll(Long userId, UUID id, WeekRequest request) {
		var running = running(userId, id);
		var byCode = running.taken().stream().collect(Collectors.toMap(a -> a.getComponent().getCode(), a -> a));
		request.coursesOrEmpty().forEach(course -> {
			var attempt = byCode.get(course.code());
			if (attempt != null) {
				replace(attempt, course);
			}
		});
		return running(running.term(), running.institution());
	}

	private record Running(StudentTerm term, Institution institution, List<Attempt> taken) {
	}

	private Running running(Long userId, UUID id) {
		var enrollment = planSave.ownMainPlan(userId, id).getEnrollment();
		var institution = enrollment.getCurriculum().getCourse().getInstitution();
		var term = runningTerm(enrollment, institution)
				.orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "week.not-running"));
		return new Running(term, institution, attempts.findByStudentTerm(term).stream().filter(a -> a.getResult() == null).toList());
	}

	private void replace(Attempt attempt, WeekCourseRequest request) {
		var given = request.meetingsOrEmpty();
		if (given.size() > MAX_MEETINGS) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "week.meeting.too-many", MAX_MEETINGS);
		}
		var parsed = given.stream().map(m -> parse(attempt, m)).toList();
		meetings.deleteByAttempt(attempt);
		meetings.flush();
		meetings.saveAll(parsed);
		attempt.assignTeacher(blankToNull(request.teacher(), 120));
	}

	private static ClassMeeting parse(Attempt attempt, WeekCourseRequest.Meeting m) {
		try {
			var startsAt = LocalTime.parse(m.startsAt());
			var endsAt = LocalTime.parse(m.endsAt());
			if (m.weekday() == null || m.weekday() < 1 || m.weekday() > 6 || !endsAt.isAfter(startsAt)) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "week.meeting.invalid");
			}
			return new ClassMeeting(attempt, m.weekday(), startsAt, endsAt, blankToNull(m.room(), 60));
		}
		catch (DateTimeParseException | NullPointerException e) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "week.meeting.invalid");
		}
	}

	private static String blankToNull(String text, int max) {
		if (text == null || text.isBlank()) {
			return null;
		}
		var value = text.strip();
		if (value.length() > max) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "week.text.too-long", max);
		}
		return value;
	}

	public record Calendar(String term, String body) {
	}

	@Transactional(readOnly = true)
	public Calendar calendar(Long userId, UUID id) {
		var enrollment = planSave.ownMainPlan(userId, id).getEnrollment();
		var institution = enrollment.getCurriculum().getCourse().getInstitution();
		var term = runningTerm(enrollment, institution)
				.orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "week.calendar.empty"));
		var period = calendar.period(institution, Semester.parse(term.getTerm()));
		var taken = attempts.findByStudentTerm(term).stream().filter(a -> a.getResult() == null).toList();
		var events = meetings.findByAttemptInOrderByWeekdayAscStartsAtAsc(taken).stream().map(m -> {
			var component = m.getAttempt().getComponent();
			var teacher = m.getAttempt().getTeacher();
			return new IcsWriter.Event("meeting-" + m.getId() + "@gradua.ai", m.getWeekday(), m.getStartsAt(), m.getEndsAt(),
					component.getName(), m.getRoom(), component.getCode() + (teacher == null ? "" : " · " + teacher));
		}).toList();
		if (events.isEmpty()) {
			throw new BusinessException(HttpStatus.NOT_FOUND, "week.calendar.empty");
		}
		var today = calendar.today();
		var from = today.isAfter(period.startsOn()) ? today : period.startsOn();
		var stamp = LocalDateTime.now(clock.withZone(ZoneOffset.UTC));
		return new Calendar(term.getTerm(), IcsWriter.write(events, from, period.endsOn(), clock.getZone(), stamp));
	}
}
