package br.com.graduaai.dto;

import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

// Minha semana (B2). mode: week (semestre em curso, com aulas), enroll (falta confirmar a matrícula)
// ou preview (fora do período: o próximo semestre do plano, sem aulas).
public record WeekResponse(String mode, String term, LocalDate startsOn, LocalDate endsOn, boolean approximate,
		List<WeekCourse> courses, List<Clash> clashes) {

	@Schema(name = "WeekCourse")
	public record WeekCourse(String code, String name, int hours, @Schema(nullable = true) String teacher,
			List<Meeting> meetings) {
	}

	// weekday: 1 segunda a 6 sábado; horas em HH:mm.
	@Schema(name = "WeekMeeting")
	public record Meeting(int weekday, String startsAt, String endsAt, @Schema(nullable = true) String room) {
	}

	// O trecho em que duas aulas se cruzam.
	@Schema(name = "WeekClash")
	public record Clash(int weekday, String startsAt, String endsAt, List<String> codes) {
	}
}
