package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ImportStatus {
	PROCESSING(0, "Processando"),
	COMPLETED(1, "Concluída"),
	FAILED(2, "Falhou");

	@EnumeratedValue
	private final int value;
	private final String label;

}
