package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum IdentityProvider {
	GOOGLE(1, "Google");

	@EnumeratedValue
	private final int value;
	private final String label;
}
