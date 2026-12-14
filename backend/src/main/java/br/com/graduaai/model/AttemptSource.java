package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AttemptSource {
	STUDENT(0, "Informado pelo aluno"),
	SHORTCUT(1, "Atalho do semestre"),
	TRANSCRIPT(2, "Histórico importado");

	@EnumeratedValue
	private final int value;
	private final String label;
}
