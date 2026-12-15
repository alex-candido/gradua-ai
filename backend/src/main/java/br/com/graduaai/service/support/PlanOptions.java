package br.com.graduaai.service.support;

import java.util.OptionalInt;
import java.util.Set;

import br.com.graduaai.model.Curriculum.HourLimits;

public record PlanOptions(
		int maxHoursPerTerm,
		Integer maxComponentsPerTerm,
		Set<String> deferred,
		Set<String> added,
		int maxHoursWithAdded,
		Set<String> dropped) {

	public PlanOptions {
		deferred = deferred == null ? Set.of() : Set.copyOf(deferred);
		added = added == null ? Set.of() : Set.copyOf(added);
		dropped = dropped == null ? Set.of() : Set.copyOf(dropped);
		maxHoursWithAdded = Math.max(maxHoursWithAdded, maxHoursPerTerm);
	}

	public PlanOptions(int maxHoursPerTerm, Integer maxComponentsPerTerm, Set<String> deferred, Set<String> added) {
		this(maxHoursPerTerm, maxComponentsPerTerm, deferred, added, maxHoursPerTerm, Set.of());
	}

	public PlanOptions(int maxHoursPerTerm, Integer maxComponentsPerTerm, Set<String> deferred, Set<String> added,
			Set<String> dropped) {
		this(maxHoursPerTerm, maxComponentsPerTerm, deferred, added, maxHoursPerTerm, dropped);
	}

	public PlanOptions within(HourLimits limits) {
		int hours = maxHoursPerTerm <= 0
				? limits.maxHoursPerTerm()
				: Math.clamp(maxHoursPerTerm, limits.minHoursPerTerm(), limits.maxHoursPerTerm());

		Integer components = maxComponentsPerTerm == null || maxComponentsPerTerm < 1
				? null
				: maxComponentsPerTerm;

		return new PlanOptions(hours, components, deferred, added, limits.maxHoursPerTerm(), dropped);
	}

	public boolean isDropped(String code) {
		return dropped.contains(code);
	}

	public boolean isDeferred(String code, int term) {
		return deferred.contains(code + "-" + term);
	}

	public OptionalInt addedTerm(String code) {
		return added.stream()
				.filter(value -> value.startsWith(code + "-"))
				.map(value -> value.substring(code.length() + 1))
				.filter(term -> term.matches("\\d{1,2}"))
				.mapToInt(Integer::parseInt)
				.min();
	}

	public PlanOptions without(String adjustment) {
		return new PlanOptions(
				maxHoursPerTerm,
				maxComponentsPerTerm,
				minus(deferred, adjustment),
				minus(added, adjustment),
				maxHoursWithAdded,
				dropped);
	}

	private static Set<String> minus(Set<String> set, String value) {
		return Set.copyOf(set.stream().filter(v -> !v.equals(value)).toList());
	}
}
