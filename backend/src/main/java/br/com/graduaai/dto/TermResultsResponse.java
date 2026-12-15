package br.com.graduaai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// O plano depois do "Como foi?", com a formatura antes e depois para mostrar o que mudou.
public record TermResultsResponse(
		@Schema(nullable = true) String graduationBefore,
		@Schema(nullable = true) String graduationAfter,
		PlanDetailResponse plan) {
}
