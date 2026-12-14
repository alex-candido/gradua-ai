package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EnrollmentStatus {
	ACTIVE(0, "Ativo"),
	GRADUATED(1, "Formado"),
	CLOSED(2, "Encerrado"),
	DRAFT(3, "Rascunho");

	@EnumeratedValue
	private final int value;
	private final String label;
}
