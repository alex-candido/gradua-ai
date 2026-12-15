package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StudentTermStatus {
	IN_PROGRESS(0, "Em curso"),
	COMPLETED(1, "Concluído"),
	LOCKED(2, "Trancado");

	@EnumeratedValue
	private final int value;
	private final String label;
}
