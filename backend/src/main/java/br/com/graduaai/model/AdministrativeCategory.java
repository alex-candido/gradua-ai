package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AdministrativeCategory {
	FEDERAL(0, "Federal", "Federais"),
	STATE(1, "Estadual", "Estaduais"),
	MUNICIPAL(2, "Municipal", "Municipais"),
	PRIVATE(3, "Particular", "Particulares");

	@EnumeratedValue
	private final int value;
	private final String label;
	private final String pluralLabel;

}
