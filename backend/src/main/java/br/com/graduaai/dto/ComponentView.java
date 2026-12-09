package br.com.graduaai.dto;

import java.util.List;

import br.com.graduaai.model.CurriculumComponent;
import io.swagger.v3.oas.annotations.media.Schema;

public record ComponentView(
		String code,
		String name,
		int workloadHours,
		String kind,
		String nature,
		boolean mandatory,
		@Schema(nullable = true) Integer suggestedTerm,
		boolean inTrack,
		List<String> missing) {

	public static ComponentView of(CurriculumComponent item, boolean inTrack, List<String> missing) {
		var component = item.getComponent();

		return new ComponentView(
				component.getCode(),
				component.getName(),
				component.getWorkloadHours(),
				component.kindLabel(),
				item.getNature().getLabel(),
				item.isMandatory(),
				item.getSuggestedTerm(),
				inTrack,
				List.copyOf(missing));
	}

}
