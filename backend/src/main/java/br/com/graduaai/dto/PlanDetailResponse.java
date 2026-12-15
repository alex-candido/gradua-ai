package br.com.graduaai.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

public record PlanDetailResponse(
		UUID id,
		@Schema(allowableValues = { "main", "scenario" }) String kind,
		String name,
		@Schema(description = "O plano principal do curso; igual a id quando este é o principal") UUID mainId,
		String institution,
		String institutionSlug,
		String course,
		String courseName,
		String curriculum,
		String entry,
		List<String> done,
		Map<String, Integer> activityHours,
		@Schema(nullable = true) String track,
		@Schema(nullable = true) Integer maxHours,
		@Schema(nullable = true) Integer maxCourses,
		List<AdjustmentResponse> adjustments,
		PlanView plan,
		CycleResponse cycle) {
}
