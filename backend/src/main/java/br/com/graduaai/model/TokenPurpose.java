package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TokenPurpose {
	EMAIL_CONFIRMATION(1, "Confirmar e-mail"),
	PASSWORD_RESET(2, "Redefinir senha");

	@EnumeratedValue
	private final int value;
	private final String label;
}
