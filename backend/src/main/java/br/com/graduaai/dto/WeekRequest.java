package br.com.graduaai.dto;

import java.util.List;

// Vários horários de uma vez (a lista do comprovante de matrícula).
public record WeekRequest(List<WeekCourseRequest> courses) {
	public List<WeekCourseRequest> coursesOrEmpty() {
		return courses == null ? List.of() : courses;
	}
}
