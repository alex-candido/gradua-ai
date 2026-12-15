package br.com.graduaai.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.model.AttemptSource;
import br.com.graduaai.model.Enrollment;
import br.com.graduaai.model.Institution;
import br.com.graduaai.model.StudentTerm;
import br.com.graduaai.model.StudentTermStatus;
import br.com.graduaai.repository.AttemptRepository;
import br.com.graduaai.repository.AcademicTermRepository;
import br.com.graduaai.repository.StudentTermRepository;
import br.com.graduaai.service.support.Semester;
import lombok.RequiredArgsConstructor;

// Datas dos semestres pelo calendário da instituição, ou aproximadas quando o semestre não está cadastrado (spec B1, seção 4).
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TermCalendar {
	static final MonthDay FIRST_STARTS = MonthDay.of(3, 1);
	static final MonthDay FIRST_ENDS = MonthDay.of(7, 15);
	static final MonthDay SECOND_STARTS = MonthDay.of(8, 1);
	static final MonthDay SECOND_ENDS = MonthDay.of(12, 15);

	public record Period(Semester term, LocalDate startsOn, LocalDate endsOn, boolean approximate) {
	}

	private final AcademicTermRepository terms;
	private final StudentTermRepository studentTerms;
	private final AttemptRepository attempts;
	private final Clock clock;

	public LocalDate today() {
		return LocalDate.now(clock);
	}

	public Period period(Institution institution, Semester term) {
		return terms.findByInstitutionAndCode(institution, term.code())
				.map(t -> new Period(term, t.getStartsOn(), t.getEndsOn(), false))
				.orElseGet(() -> approximate(term));
	}

	// O semestre cujo período contém hoje; entre dois semestres, o próximo a começar.
	public Period current(Institution institution) {
		var today = today();
		var first = new Semester(today.getYear() - 1, 2);
		return Stream.iterate(first, term -> term.plus(1)).limit(4)
				.map(term -> period(institution, term))
				.filter(period -> !period.endsOn().isBefore(today))
				.findFirst()
				.orElseGet(() -> period(institution, first.plus(4)));
	}

	// O plano começa no semestre atual enquanto ele não foi começado no ciclo; depois, no seguinte.
	public Semester planStart(Enrollment enrollment) {
		var current = current(enrollment.getCurriculum().getCourse().getInstitution()).term();
		boolean started = studentTerms.findByEnrollmentOrderByTerm(enrollment).stream()
				.anyMatch(term -> term.getTerm().equals(current.code()) && isCycle(term));
		return started ? current.plus(1) : current;
	}

	// Semestre do ciclo: em curso, trancado ou com resultado registrado no ciclo; o histórico inicial não conta.
	public boolean isCycle(StudentTerm term) {
		return term.getStatus() != StudentTermStatus.COMPLETED || attempts.existsByStudentTermAndSource(term, AttemptSource.CYCLE);
	}

	private static Period approximate(Semester term) {
		return term.half() == 1
				? new Period(term, FIRST_STARTS.atYear(term.year()), FIRST_ENDS.atYear(term.year()), true)
				: new Period(term, SECOND_STARTS.atYear(term.year()), SECOND_ENDS.atYear(term.year()), true);
	}
}
