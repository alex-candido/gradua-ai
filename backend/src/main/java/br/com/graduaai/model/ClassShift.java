package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ClassShift {
	MORNING(0, "M", "Manhã"),
	AFTERNOON(1, "T", "Tarde"),
	EVENING(2, "N", "Noite");

	@EnumeratedValue
	private final int value;
	private final String letter;
	private final String label;
}
