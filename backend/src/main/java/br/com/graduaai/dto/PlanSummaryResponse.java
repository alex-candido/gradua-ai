package br.com.graduaai.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

public record PlanSummaryResponse(
		UUID id,
		String institution,
		String course,
		String courseName,
		String curriculum,
		int percentDone,
		@Schema(nullable = true) String graduation) {
}
