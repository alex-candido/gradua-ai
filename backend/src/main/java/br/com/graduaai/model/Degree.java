package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Degree {
	BACHELOR(0, "Bacharelado"),
	LICENTIATE(1, "Licenciatura"),
	TECHNOLOGIST(2, "Tecnólogo");

	@EnumeratedValue
	private final int value;
	private final String label;

}
