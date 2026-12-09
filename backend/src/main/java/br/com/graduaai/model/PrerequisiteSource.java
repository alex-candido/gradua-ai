package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PrerequisiteSource {
	OFFICIAL(0, "Oficial"),
	SUGGESTED(1, "Sugerido");

	@EnumeratedValue
	private final int value;
	private final String label;
}
