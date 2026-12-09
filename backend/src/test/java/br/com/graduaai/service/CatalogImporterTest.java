package br.com.graduaai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.config.support.CsvFile.Row;
import br.com.graduaai.service.support.Dataset;
import br.com.graduaai.service.support.DatasetReader;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CatalogImporterTest {
	private static final String SNAPSHOT = """
			SELECT string_agg(t, '|' ORDER BY t) FROM (
			  SELECT 'i' || id || slug || name || coalesce(removed_at::text, '') AS t FROM institutions
			  UNION ALL SELECT 'p' || id || slug || name || coalesce(removed_at::text, '') FROM campuses
			  UNION ALL SELECT 'c' || id || slug || name || coalesce(removed_at::text, '') FROM courses
			  UNION ALL SELECT 'e' || id || code || current || coalesce(removed_at::text, '') FROM curricula
			  UNION ALL SELECT 'k' || id || code || name || workload_hours || coalesce(removed_at::text, '') FROM curricular_components
			  UNION ALL SELECT 'm' || count(*) FROM curriculum_components
			  UNION ALL SELECT 'r' || count(*) || sum(source) FROM curriculum_component_prerequisites
			) s""";

	@Autowired
	CatalogImporter importer;
	@Autowired
	DatasetReader reader;
	@Autowired
	JdbcTemplate jdbc;

	private Dataset source() {
		return reader.read(URI.create(Path.of("src/test/resources/dados").toUri().toString()));
	}

	@AfterEach
	void restore() {
		importer.syncCatalog(source());
	}

	@Test
	void shouldNotChangeAnythingWhenTheSameVersionIsImportedTwice() {
		importer.syncCatalog(source());
		var before = jdbc.queryForObject(SNAPSHOT, String.class);
		importer.syncCatalog(source());
		assertThat(jdbc.queryForObject(SNAPSHOT, String.class)).isEqualTo(before);
	}

	@Test
	void shouldKeepTheIdAndMarkRemovedAtWhenAComponentLeavesTheSource() {
		var id = jdbc.queryForObject("SELECT id FROM curricular_components WHERE code = 'CK0002'", Long.class);
		importer.syncCatalog(without(source(), "CK0002"));
		assertThat(jdbc.queryForObject("SELECT removed_at IS NOT NULL FROM curricular_components WHERE id = ?",
				Boolean.class, id)).isTrue();

		importer.syncCatalog(source());
		assertThat(jdbc.queryForObject("SELECT removed_at IS NULL FROM curricular_components WHERE id = ?",
				Boolean.class, id)).isTrue();
	}

	@Test
	void shouldKeepTheCatalogWhenTheImportFails() {
		var before = jdbc.queryForObject(SNAPSHOT, String.class);
		var data = source();
		var broken = new Dataset(data.institutions(), data.campuses(), data.components(), data.equivalences(),
				data.courses().stream().map(CatalogImporterTest::onMissingCampus).toList(),
				data.curricula(), data.curriculumComponents(), data.prerequisites(), data.suggestedPrerequisites(),
				data.tracks());
		assertThatThrownBy(() -> importer.syncCatalog(broken)).isInstanceOf(IllegalStateException.class);
		assertThat(jdbc.queryForObject(SNAPSHOT, String.class)).isEqualTo(before);
	}

	@Test
	void shouldGiveEachCourseASlugWithInstitutionAndCampus() {
		assertThat(jdbc.queryForList("SELECT slug FROM courses", String.class)).allMatch(s -> s.startsWith("ufc-"));
	}

	private static Dataset without(Dataset d, String code) {
		Predicate<Row> keep = row -> !code.equals(row.values().get("code"))
				&& !code.equals(row.values().get("component_code"))
				&& !code.equals(row.values().get("prerequisite_code"));
		return new Dataset(d.institutions(), d.campuses(), filter(d.components(), keep), filter(d.equivalences(), keep),
				d.courses(), d.curricula(), filter(d.curriculumComponents(), keep), filter(d.prerequisites(), keep),
				filter(d.suggestedPrerequisites(), keep), d.tracks());
	}

	private static Row onMissingCampus(Row row) {
		var values = new java.util.HashMap<>(row.values());
		values.put("campus_slug", "inexistente");
		return new Row(values);
	}

	private static List<Row> filter(List<Row> rows, Predicate<Row> keep) {
		return rows.stream().filter(keep).toList();
	}
}
