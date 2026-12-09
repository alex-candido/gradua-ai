package br.com.graduaai.dto;

import java.util.List;

public record PlannedTerm(int number, List<ComponentView> components, int hours) {
	public static PlannedTerm of(int number, List<ComponentView> components) {
		int hours = components.stream().mapToInt(ComponentView::workloadHours).sum();

		return new PlannedTerm(number, components, hours);
	}
}
