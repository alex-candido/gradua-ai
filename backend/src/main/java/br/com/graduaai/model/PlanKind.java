package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PlanKind {
	MAIN(0, "Principal"),
	SCENARIO(1, "Cenário");

	@EnumeratedValue
	private final int value;
	private final String label;
}
