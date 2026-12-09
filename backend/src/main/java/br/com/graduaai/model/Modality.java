package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Modality {
	IN_PERSON(0, "Presencial"),
	DISTANCE(1, "A distância"),
	BLENDED(2, "Semi-presencial");

	@EnumeratedValue
	private final int value;
	private final String label;

}
