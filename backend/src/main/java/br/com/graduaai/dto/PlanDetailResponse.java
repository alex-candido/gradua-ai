package br.com.graduaai.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

public record PlanDetailResponse(
		UUID id,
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
