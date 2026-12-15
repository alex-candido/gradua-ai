package br.com.graduaai.dto;

import java.util.List;

// O horário de uma cadeira: as aulas (dia 1 segunda a 6 sábado, horas HH:mm, sala opcional) e o professor.
public record WeekCourseRequest(String code, List<Meeting> meetings, String teacher) {
	public record Meeting(Integer weekday, String startsAt, String endsAt, String room) {
	}

	public List<Meeting> meetingsOrEmpty() {
		return meetings == null ? List.of() : meetings;
	}
}
