package br.com.graduaai.service.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class CourseAppearanceTest {
	private final CourseAppearance appearance = new CourseAppearance();

	@Test
	void appearanceFallsBackToArea() {
		assertEquals("heart-pulse", appearance.of("odontologia-sobral", "Odontologia (Sobral)").icon());
		assertEquals("hard-hat", appearance.of("engenharia-de-pesca", "Engenharia de Pesca").icon());
		assertEquals("cpu", appearance.of("ciencia-de-dados-itapaje", "Ciência de Dados (Itapajé)").icon());
		assertEquals("graduation-cap", appearance.of("letras", "Letras").icon());
	}

	@Test
	void listedCourseKeepsItsOwnLook() {
		var look = appearance.of("engenharia-de-telecomunicacoes", "Engenharia de Telecomunicações");

		assertEquals("radio-tower", look.icon());
		assertEquals("#0f8a7e", look.color());
	}

	@Test
	void everyCourseGetsAColor() {
		assertNotNull(appearance.of("letras", "Letras").color());
	}
}
