package br.com.graduaai.service.support;

import static java.util.stream.Collectors.toCollection;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

import br.com.graduaai.dto.CoherenceAlert;
import br.com.graduaai.model.Activity;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.support.Transcript;

public final class CoherenceAlerts {
	private CoherenceAlerts() {
	}

	public static List<CoherenceAlert> of(Curriculum curriculum, Transcript informed) {
		var names = ComponentNames.of(curriculum);
		var alerts = new ArrayList<CoherenceAlert>();

		for (var item : curriculum.getComponents()) {
			alerts.addAll(missingPrerequisites(item, informed, names));
			tooManyHours(item, informed).ifPresent(alerts::add);
		}
		skippedTerms(curriculum, informed).ifPresent(alerts::add);

		return alerts;
	}

	private static List<CoherenceAlert> missingPrerequisites(
			CurriculumComponent item,
			Transcript informed,
			ComponentNames names) {
		var component = item.getComponent();
		if (!informed.hasPassed(component.getCode())) {
			return List.of();
		}

		var missing = names.namesOf(item.prerequisite().missingFor(informed));

		return missing.stream()
				.map(name -> new CoherenceAlert(
						"prerequisite",
						component.getCode(),
						"Você marcou " + component.getName() + " sem " + name + ", que é pré-requisito."))
				.toList();
	}

	private static Optional<CoherenceAlert> tooManyHours(CurriculumComponent item, Transcript informed) {
		var component = item.getComponent();
		int informedHours = informed.hoursOf(component.getCode());
		int requiredHours = component.getWorkloadHours();

		if (!(component instanceof Activity) || informedHours <= requiredHours) {
			return Optional.empty();
		}

		return Optional.of(new CoherenceAlert(
				"activity-hours",
				component.getCode(),
				component.getName() + ": " + informedHours + " h informadas, mas o curso exige " + requiredHours + " h."));
	}

	private static Optional<CoherenceAlert> skippedTerms(Curriculum curriculum, Transcript informed) {
		var regular = curriculum.getComponents().stream()
				.filter(item -> item.isMandatory() && !(item.getComponent() instanceof Activity))
				.filter(item -> item.getSuggestedTerm() != null)
				.toList();

		var terms = regular.stream()
				.map(CurriculumComponent::getSuggestedTerm)
				.collect(toCollection(TreeSet::new));

		var marked = regular.stream()
				.filter(item -> informed.hasPassed(item.getComponent().getCode()))
				.map(CurriculumComponent::getSuggestedTerm)
				.collect(toCollection(TreeSet::new));

		if (marked.isEmpty()) {
			return Optional.empty();
		}

		var skipped = terms.headSet(marked.last()).stream()
				.filter(term -> !marked.contains(term))
				.toList();

		if (skipped.isEmpty()) {
			return Optional.empty();
		}

		return Optional.of(new CoherenceAlert(
				"skipped-term",
				"term-" + skipped.getFirst(),
				"Você marcou cadeiras do " + marked.last() + "º semestre, mas nenhuma do " + ordinals(skipped) + "."));
	}

	private static String ordinals(List<Integer> terms) {
		var numbers = terms.stream().map(term -> term + "º").toList();
		if (numbers.size() == 1) {
			return numbers.getFirst();
		}

		var allButLast = numbers.subList(0, numbers.size() - 1);
		return String.join(", ", allButLast) + " e do " + numbers.getLast();
	}
}
