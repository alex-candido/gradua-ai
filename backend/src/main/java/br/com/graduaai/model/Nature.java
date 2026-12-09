package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Nature {
	MANDATORY(0, "Obrigatória"),
	ELECTIVE(1, "Optativa");

	@EnumeratedValue
	private final int value;
	private final String label;

}
