package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AttemptResult {
	PASSED(0, "Aprovado"),
	FAILED(1, "Reprovado"),
	WITHDRAWN(2, "Trancado"),
	CREDITED(3, "Aproveitado");

	@EnumeratedValue
	private final int value;
	private final String label;
}
