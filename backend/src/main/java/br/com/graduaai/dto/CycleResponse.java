package br.com.graduaai.dto;

import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

// O ciclo do semestre de um curso: o semestre atual, o passo pendente e os semestres já começados (spec B1).
public record CycleResponse(
		Period current,
		@Schema(nullable = true, description = "enroll ou results") String pending,
		@Schema(nullable = true) String pendingTerm,
		List<Term> terms) {

	@Schema(name = "CyclePeriod")
	public record Period(String term, LocalDate startsOn, LocalDate endsOn, boolean approximate) {
	}

	@Schema(name = "CycleTerm")
	public record Term(String term, String status, LocalDate startsOn, LocalDate endsOn, boolean approximate,
			List<Course> components) {
	}

	@Schema(name = "CycleCourse")
	public record Course(String code, String name, @Schema(nullable = true, description = "passed, failed ou withdrawn") String result,
			@Schema(nullable = true) Integer hours) {
	}
}
