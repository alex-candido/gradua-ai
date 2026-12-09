package br.com.graduaai.dto;

import java.util.List;

public record PlanResult(
		int maxHoursPerTerm,
		List<PlannedTerm> terms,
		List<ComponentView> alongTheWay,
		List<ComponentView> unplanned,
		int missingElectiveHours) {
}
