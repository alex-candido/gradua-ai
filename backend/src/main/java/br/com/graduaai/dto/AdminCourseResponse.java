package br.com.graduaai.dto;

import java.time.Instant;
import java.util.List;

public record AdminCourseResponse(String slug, String name, String institution, String campus, Instant removedAt,
		List<Curriculum> curricula) {
	public record Curriculum(String code, boolean current, Instant removedAt) {
	}
}
