package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Shift {
	MORNING(0, "Matutino"),
	AFTERNOON(1, "Vespertino"),
	EVENING(2, "Noturno"),
	FULL_TIME(3, "Integral");

	@EnumeratedValue
	private final int value;
	private final String label;

}
