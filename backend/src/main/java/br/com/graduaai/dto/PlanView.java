package br.com.graduaai.dto;

import java.util.List;

import org.hibernate.Hibernate;

import br.com.graduaai.model.Activity;
import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.support.Transcript;
import io.swagger.v3.oas.annotations.media.Schema;

public record PlanView(
		ProgressReport progress,
		@Schema(nullable = true) String track,
		int maxHoursPerTerm,
		@Schema(nullable = true) Integer maxComponentsPerTerm,
		List<String> deferred,
		List<String> added,
		int minHoursPerTerm,
		int maxHoursAllowed,
		List<PlanTerm> terms,
		List<ComponentView> alongTheWay,
		List<ComponentView> unplanned,
		int missingElectiveHours,
		List<ComponentView> available,
		List<ComponentView> blocked,
		List<Completed> completed,
		List<Adjustment> adjustments,
		@Schema(nullable = true) String graduation) {

	public record PlanTerm(
			int number,
			String label,
			int hours,
			List<ComponentView> components,
			List<String> addable) {
	}

	public record Adjustment(
			String kind,
			String code,
			int term,
			String label,
			boolean applied,
			List<String> moved,
			@Schema(nullable = true) String graduationWithout) {
	}

	public record Completed(
			String code,
			String name,
			int workloadHours,
			int completedHours,
			String kind,
			String nature,
			boolean mandatory,
			@Schema(nullable = true) Integer suggestedTerm,
			boolean byEquivalence) {

		public static Completed of(CurriculumComponent item, Transcript transcript, List<String> informed) {
			var component = item.getComponent();
			boolean byEquivalence = !(Hibernate.unproxy(component) instanceof Activity) && !informed.contains(component.getCode());

			return new Completed(
					component.getCode(),
					component.getName(),
					component.getWorkloadHours(),
					component.completedHours(transcript),
					component.kindLabel(),
					item.getNature().getLabel(),
					item.isMandatory(),
					item.getSuggestedTerm(),
					byEquivalence);
		}
	}
}
