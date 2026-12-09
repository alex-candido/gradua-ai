package br.com.graduaai.model.support;

import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ComponentRequirement extends Requirement {
	private final String code;

	@Override
	public boolean isSatisfiedBy(Transcript transcript) {
		return transcript.hasPassed(code);
	}

	@Override
	public List<String> missingFor(Transcript transcript) {
		return isSatisfiedBy(transcript) ? List.of() : List.of(code);
	}

	@Override
	public String describe() {
		return code;
	}
}
