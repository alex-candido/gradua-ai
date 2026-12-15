package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AdjustmentKind {
	PIN(0, "Fixar no semestre"),
	DEFER(1, "Adiar"),
	DROP(2, "Tirar do plano");

	@EnumeratedValue
	private final int value;
	private final String label;
}
