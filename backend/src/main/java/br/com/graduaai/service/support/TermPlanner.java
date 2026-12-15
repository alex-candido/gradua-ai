package br.com.graduaai.service.support;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.support.Transcript;

public class TermPlanner {
	private final List<CurriculumComponent> pending;
	private final PlanOptions options;
	private int missingElectiveHours;
	private int term;
	private Transcript planned;

	public TermPlanner(
			List<CurriculumComponent> pending,
			Transcript transcript,
			PlanOptions options,
			int missingElectiveHours) {
		this.pending = new ArrayList<>(pending);
		this.planned = transcript;
		this.options = options;
		this.missingElectiveHours = missingElectiveHours;
	}

	public List<CurriculumComponent> nextTerm() {
		term++;
		var chosen = new ArrayList<CurriculumComponent>();

		int total = takeAddedHere(chosen);
		fill(chosen, total);

		planned = planned.withPassed(chosen.stream().map(item -> item.getComponent().getCode()).toList());
		return chosen;
	}

	private int takeAddedHere(List<CurriculumComponent> chosen) {
		int total = 0;

		for (var it = pending.iterator(); it.hasNext();) {
			var item = it.next();
			boolean fitsTotal = total + hours(item) <= options.maxHoursWithAdded();

			// Fixada pelo aluno: entra mesmo sem os pré-requisitos (spec A3, decisão 4).
			if (addedHere(item) && fitsTotal) {
				total += take(item, chosen, it);
			}
		}

		return total;
	}

	private void fill(List<CurriculumComponent> chosen, int total) {
		int load = 0;
		int count = 0;

		for (var it = pending.iterator(); it.hasNext();) {
			var item = it.next();
			boolean fitsTotal = total + hours(item) <= options.maxHoursWithAdded();

			if (fits(item, load, count) && fitsTotal) {
				int hours = take(item, chosen, it);
				load += hours;
				total += hours;
				count++;
			}
		}
	}

	private int take(CurriculumComponent item, List<CurriculumComponent> chosen, Iterator<CurriculumComponent> it) {
		chosen.add(item);
		it.remove();

		if (!item.isMandatory()) {
			missingElectiveHours -= hours(item);
		}

		return hours(item);
	}

	private boolean addedHere(CurriculumComponent item) {
		return addedTerm(item) == term;
	}

	private boolean addedLater(CurriculumComponent item) {
		return addedTerm(item) > term;
	}

	private int addedTerm(CurriculumComponent item) {
		return options.addedTerm(item.getComponent().getCode()).orElse(0);
	}

	private boolean fits(CurriculumComponent item, int load, int count) {
		boolean electiveNotNeeded = !item.isMandatory() && missingElectiveHours <= 0;
		var limit = options.maxComponentsPerTerm();

		return !electiveNotNeeded
				&& load + hours(item) <= options.maxHoursPerTerm()
				&& (limit == null || count < limit)
				&& !options.isDeferred(item.getComponent().getCode(), term)
				&& !addedLater(item)
				&& item.prerequisite().isSatisfiedBy(planned);
	}

	private static int hours(CurriculumComponent item) {
		return item.getComponent().getWorkloadHours();
	}

	public List<CurriculumComponent> remaining() {
		return Collections.unmodifiableList(pending);
	}

	public int missingElectiveHours() {
		return Math.max(0, missingElectiveHours);
	}
}
