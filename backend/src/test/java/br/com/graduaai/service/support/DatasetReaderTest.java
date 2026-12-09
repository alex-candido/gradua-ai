package br.com.graduaai.service.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class DatasetReaderTest {
	private static final URI FIXTURE = Path.of("src/test/resources/dados").toUri();

	private final DatasetReader reader = new DatasetReader();

	@Test
	void readsLocalFixture() {
		var dataset = reader.read(FIXTURE);

		assertEquals(1, dataset.institutions().size());
		assertEquals(1, dataset.campuses().size());
		assertEquals(3, dataset.components().size());
		assertEquals(0, dataset.equivalences().size());
		assertEquals(1, dataset.courses().size());
		assertEquals(1, dataset.curricula().size());
		assertEquals(3, dataset.curriculumComponents().size());
		assertEquals(1, dataset.prerequisites().size());
		assertEquals(1, dataset.suggestedPrerequisites().size());
		assertEquals(0, dataset.tracks().size());
	}

	@Test
	void rowsCarryTheKeysOfTheirParents() {
		var dataset = reader.read(FIXTURE);
		var item = dataset.curriculumComponents().getFirst();

		assertEquals("ufc", item.get("institution_slug"));
		assertEquals("pici", item.get("campus_slug"));
		assertEquals("ciencia-de-dados", item.get("course_slug"));
		assertEquals("2024.1", item.get("curriculum_code"));
		assertEquals("CK0003", dataset.suggestedPrerequisites().getFirst().get("component_code"));
	}

	@Test
	void quotedNameKeepsItsComma() {
		var names = reader.read(FIXTURE).components().stream().map(row -> row.get("name")).toList();

		assertEquals("Verificação, Validação e Teste", names.get(1));
	}

	@Test
	void blankTermHoursBecomeNull() {
		var curriculum = reader.read(FIXTURE).curricula().getFirst();

		assertNull(curriculum.numberOrNull("min_hours_per_term"));
		assertNull(curriculum.numberOrNull("max_hours_per_term"));
	}

	@Test
	void missingDatasetIsReported() {
		assertThrows(DatasetNotFoundException.class, () -> reader.read(Path.of("src/test/resources/nada").toUri()));
	}
}
