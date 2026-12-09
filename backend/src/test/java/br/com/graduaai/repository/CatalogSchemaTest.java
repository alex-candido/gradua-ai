package br.com.graduaai.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.TestcontainersConfiguration;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CatalogSchemaTest {
	@Autowired
	JdbcTemplate jdbc;

	long institution;
	long pici;
	long quixada;

	@BeforeEach
	void catalog() {
		institution = id("INSERT INTO institutions (slug, acronym, name, category, organization, city, state) "
				+ "VALUES ('ufc', 'UFC', 'Universidade Federal do Ceará', 0, 0, 'Fortaleza', 'CE') RETURNING id");
		pici = campus("pici");
		quixada = campus("quixada");
	}

	@Test
	void shouldRejectTheSameCourseSlugOnAnotherCampus() {
		course(pici, "ufc-engenharia-de-software");
		assertThatThrownBy(() -> course(quixada, "ufc-engenharia-de-software"))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldKeepPrerequisiteSourceAsOfficialOrSuggested() {
		long curriculum = id("INSERT INTO curricula (course_id, code, total_min_hours, mandatory_hours, elective_min_hours, "
				+ "activity_hours, min_semesters, max_semesters, standard_semesters) "
				+ "VALUES (%d, '2024.1', 3200, 2800, 200, 200, 8, 14, 10) RETURNING id".formatted(course(pici, "ufc-pici-ec")));
		long calculo1 = component("CB0001");
		long calculo2 = component("CB0002");
		long item = id("INSERT INTO curriculum_components (curriculum_id, component_id, nature, suggested_term) "
				+ "VALUES (%d, %d, 0, 2) RETURNING id".formatted(curriculum, calculo2));
		jdbc.update("INSERT INTO curriculum_component_prerequisites (curriculum_component_id, prerequisite_id, source) "
				+ "VALUES (?, ?, 1)", item, calculo1);
		assertThatThrownBy(() -> jdbc.update("UPDATE curriculum_component_prerequisites SET source = 2"))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldAcceptOnlyTermCodesLikeYearDotPeriod() {
		jdbc.update("INSERT INTO academic_terms (institution_id, code, starts_on, ends_on, created_at, updated_at) "
				+ "VALUES (?, '2027.1', '2027-03-03', '2027-07-12', now(), now())", institution);
		assertThatThrownBy(() -> jdbc.update("INSERT INTO academic_terms (institution_id, code, starts_on, ends_on, "
				+ "created_at, updated_at) VALUES (?, '27.1', '2027-08-01', '2027-12-12', now(), now())", institution))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldKeepRemovedComponentsWithRemovedAt() {
		long component = component("CK0001");
		jdbc.update("UPDATE curricular_components SET removed_at = now() WHERE id = ?", component);
		assertThat(jdbc.queryForObject("SELECT count(*) FROM curricular_components WHERE id = ? AND removed_at IS NOT NULL",
				Integer.class, component)).isEqualTo(1);
	}

	private long campus(String slug) {
		return id(("INSERT INTO campuses (institution_id, slug, name, city, state, country) "
				+ "VALUES (%d, '%s', '%s', 'Fortaleza', 'CE', 'BR') RETURNING id").formatted(institution, slug, slug));
	}

	private long course(long campus, String slug) {
		return id(("INSERT INTO courses (campus_id, slug, name, degree, modality, shift) "
				+ "VALUES (%d, '%s', 'Curso', 0, 0, 3) RETURNING id").formatted(campus, slug));
	}

	private long component(String code) {
		return id(("INSERT INTO curricular_components (institution_id, kind, code, name, workload_hours) "
				+ "VALUES (%d, 0, '%s', 'Cadeira', 64) RETURNING id").formatted(institution, code));
	}

	private long id(String sql) {
		return jdbc.queryForObject(sql, Long.class);
	}
}
