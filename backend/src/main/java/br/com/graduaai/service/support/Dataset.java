package br.com.graduaai.service.support;

import java.util.List;

import br.com.graduaai.config.support.CsvFile.Row;

/**
 * O repositório dados-curriculares achatado em tabelas: cada linha leva as chaves dos pais
 * (institution_slug, campus_slug, course_slug, curriculum_code), como no seed antigo.
 */
public record Dataset(
		List<Row> institutions,
		List<Row> campuses,
		List<Row> components,
		List<Row> equivalences,
		List<Row> courses,
		List<Row> curricula,
		List<Row> curriculumComponents,
		List<Row> prerequisites,
		List<Row> suggestedPrerequisites,
		List<Row> tracks) {
}
