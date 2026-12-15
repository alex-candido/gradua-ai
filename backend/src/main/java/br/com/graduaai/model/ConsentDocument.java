package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConsentDocument {
	TERMS_OF_USE(1, "Termos de uso"),
	PRIVACY_POLICY(2, "Política de privacidade");

	@EnumeratedValue
	private final int value;
	private final String label;
}
