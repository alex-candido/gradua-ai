package br.com.graduaai.model;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AcademicOrganization {
	UNIVERSITY(0, "Universidade"),
	FEDERAL_INSTITUTE(1, "Instituto Federal"),
	UNIVERSITY_CENTER(2, "Centro Universitário"),
	COLLEGE(3, "Faculdade");

	@EnumeratedValue
	private final int value;
	private final String label;

}
