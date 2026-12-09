package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ActivityType {
	FINAL_PROJECT(0, "Trabalho de Conclusão de Curso", true),
	INTERNSHIP(1, "Estágio", true),
	COMPLEMENTARY(2, "Atividades Complementares", false),
	EXTENSION(3, "Extensão", false);

	@EnumeratedValue
	private final int value;
	private final String label;
	private final boolean scheduledInTerms;

}
