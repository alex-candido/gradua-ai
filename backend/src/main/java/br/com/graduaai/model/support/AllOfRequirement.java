package br.com.graduaai.model.support;

import java.util.List;

public class AllOfRequirement extends RequirementGroup {
	public AllOfRequirement(List<Requirement> children) {
		super(children);
	}

	@Override
	public boolean isSatisfiedBy(Transcript transcript) {
		return getChildren().stream().allMatch(child -> child.isSatisfiedBy(transcript));
	}

	@Override
	public List<String> missingFor(Transcript transcript) {
		return getChildren().stream()
				.flatMap(child -> child.missingFor(transcript).stream())
				.distinct()
				.toList();
	}

	@Override
	protected String connector() {
		return "E";
	}
}
