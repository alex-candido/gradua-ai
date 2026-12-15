package br.com.graduaai.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.model.Attempt;
import br.com.graduaai.model.AttemptResult;
import br.com.graduaai.model.AttemptSource;
import br.com.graduaai.model.Enrollment;
import br.com.graduaai.model.EnrollmentStatus;
import br.com.graduaai.model.StudentTerm;
import br.com.graduaai.model.StudentTermStatus;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class TrajectorySchemaTest {
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	StudentRepository students;
	@Autowired
	CurriculumRepository curricula;
	@Autowired
	CurricularComponentRepository components;
	@Autowired
	EnrollmentRepository enrollments;
	@Autowired
	StudentTermRepository terms;
	@Autowired
	AttemptRepository attempts;

	long institution;
	long student;
	long computacao;
	long software;
	long calculo;

	@BeforeEach
	void data() {
		institution = id("INSERT INTO institutions (slug, acronym, name, category, organization, city, state) "
				+ "VALUES ('teste', 'TST', 'Instituição de teste', 0, 0, 'Fortaleza', 'CE') RETURNING id");
		long campus = id(("INSERT INTO campuses (institution_id, slug, name, city, state, country) "
				+ "VALUES (%d, 'pici', 'Pici', 'Fortaleza', 'CE', 'BR') RETURNING id").formatted(institution));
		computacao = curriculum(course(campus, "tst-computacao"));
		software = curriculum(course(campus, "tst-software"));
		calculo = id(("INSERT INTO curricular_components (institution_id, kind, code, name, workload_hours) "
				+ "VALUES (%d, 0, 'CB0001', 'Cálculo I', 96) RETURNING id").formatted(institution));
		long user = id("INSERT INTO users (public_id, email, name, created_at, updated_at) "
				+ "VALUES (gen_random_uuid(), 'ana@exemplo.com', 'Ana', now(), now()) RETURNING id");
		student = id("INSERT INTO students (user_id, created_at, updated_at) VALUES (%d, now(), now()) RETURNING id"
				.formatted(user));
	}

	@Test
	void shouldAllowManyActiveEnrollmentsButOnePerCurriculum() {
		enrollment(computacao, 0);
		enrollment(software, 0);
		assertThatThrownBy(() -> enrollment(computacao, 0)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldAllowAClosedEnrollmentNextToAnActiveOneOfTheSameCurriculum() {
		jdbc.update("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, status, closed_at, "
				+ "created_at, updated_at) VALUES (gen_random_uuid(), ?, ?, '2024.1', 2, now(), now(), now())",
				student, computacao);
		enrollment(computacao, 0);
		assertThat(count("enrollments")).isEqualTo(2);
	}

	@Test
	void shouldAllowADraftWithoutStudentWhenItHasAToken() {
		draft(null, "a".repeat(64));
		assertThat(count("enrollments")).isEqualTo(1);
	}

	@Test
	void shouldRejectADraftWithoutStudentNorToken() {
		assertThatThrownBy(() -> draft(null, null)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectAnActiveEnrollmentWithoutStudent() {
		assertThatThrownBy(() -> jdbc.update("INSERT INTO enrollments (public_id, curriculum_id, entry_term, status, "
				+ "draft_token_hash, created_at, updated_at) VALUES (gen_random_uuid(), ?, '2024.1', 0, ?, now(), now())",
				computacao, "a".repeat(64))).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectATokenOutsideADraft() {
		assertThatThrownBy(() -> jdbc.update("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, "
				+ "status, draft_token_hash, created_at, updated_at) VALUES (gen_random_uuid(), ?, ?, '2024.1', 0, ?, now(), now())",
				student, computacao, "a".repeat(64))).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldLetADraftSitNextToAnActiveEnrollmentOfTheSameCurriculum() {
		enrollment(computacao, 0);
		draft(student, null);
		assertThat(count("enrollments")).isEqualTo(2);
	}

	@Test
	void shouldRequireClosedAtWhenNotActive() {
		assertThatThrownBy(() -> enrollment(computacao, 2)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectClosedAtWhileActive() {
		assertThatThrownBy(() -> jdbc.update("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, "
				+ "status, closed_at, created_at, updated_at) VALUES (gen_random_uuid(), ?, ?, '2024.1', 0, now(), now(), now())",
				student, computacao)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectAnEntryTermOutsideYearDotPeriod() {
		assertThatThrownBy(() -> jdbc.update("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, "
				+ "status, created_at, updated_at) VALUES (gen_random_uuid(), ?, ?, '24.1', 0, now(), now())",
				student, computacao)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectAStudentTermOutsideYearDotPeriod() {
		long enrollment = enrollment(computacao, 0);
		assertThatThrownBy(() -> studentTerm(enrollment, "2024")).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldKeepOneAttemptPerComponentInATerm() {
		long term = studentTerm(enrollment(computacao, 0), "2024.1");
		attempt(term);
		assertThatThrownBy(() -> attempt(term)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectZeroActivityHours() {
		long term = studentTerm(enrollment(computacao, 0), "2024.1");
		assertThatThrownBy(() -> jdbc.update("INSERT INTO attempts (student_term_id, component_id, result, hours, source, "
				+ "created_at, updated_at) VALUES (?, ?, 0, 0, 0, now(), now())", term, calculo))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldAcceptAnAttemptRegisteredInTheSemesterCycle() {
		long term = studentTerm(enrollment(computacao, 0), "2024.1");
		jdbc.update("INSERT INTO attempts (student_term_id, component_id, source, created_at, updated_at) "
				+ "VALUES (?, ?, 3, now(), now())", term, calculo);
		assertThat(count("attempts")).isEqualTo(1);
	}

	@Test
	void shouldRejectAnUnknownAttemptSource() {
		long term = studentTerm(enrollment(computacao, 0), "2024.1");
		assertThatThrownBy(() -> jdbc.update("INSERT INTO attempts (student_term_id, component_id, source, created_at, "
				+ "updated_at) VALUES (?, ?, 4, now(), now())", term, calculo)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldDeleteTheTrajectoryWithTheStudent() {
		attempt(studentTerm(enrollment(computacao, 0), "2024.1"));
		jdbc.update("DELETE FROM students WHERE id = ?", student);
		assertThat(count("enrollments") + count("student_terms") + count("attempts")).isZero();
	}

	@Test
	void shouldStoreEnumsAsTheirFixedNumbers() {
		var enrollment = enrollments.saveAndFlush(new Enrollment(students.getReferenceById(student),
				curricula.getReferenceById(computacao), "2024.1"));
		var term = terms.saveAndFlush(new StudentTerm(enrollment, "2024.1", StudentTermStatus.COMPLETED, Instant.now()));
		attempts.saveAndFlush(new Attempt(term, components.getReferenceById(calculo), AttemptResult.CREDITED, null,
				AttemptSource.STUDENT));

		assertThat(enrollment.getPublicId()).isNotNull();
		assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
		assertThat(jdbc.queryForObject("SELECT status FROM student_terms", Integer.class)).isEqualTo(1);
		assertThat(jdbc.queryForObject("SELECT result FROM attempts", Integer.class)).isEqualTo(3);
		assertThat(attempts.findByStudentTermEnrollment(enrollment)).hasSize(1);
	}

	private long course(long campus, String slug) {
		return id(("INSERT INTO courses (campus_id, slug, name, degree, modality, shift) "
				+ "VALUES (%d, '%s', 'Curso', 0, 0, 3) RETURNING id").formatted(campus, slug));
	}

	private long curriculum(long course) {
		return id(("INSERT INTO curricula (course_id, code, total_min_hours, mandatory_hours, elective_min_hours, "
				+ "activity_hours, min_semesters, max_semesters, standard_semesters) "
				+ "VALUES (%d, '2024.1', 3200, 2800, 200, 200, 8, 14, 10) RETURNING id").formatted(course));
	}

	private void draft(Long owner, String tokenHash) {
		jdbc.update("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, status, draft_token_hash, "
				+ "created_at, updated_at) VALUES (gen_random_uuid(), ?, ?, '2024.1', 3, ?, now(), now())",
				owner, computacao, tokenHash);
	}

	private long enrollment(long curriculum, int status) {
		return id(("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, status, created_at, updated_at) "
				+ "VALUES (gen_random_uuid(), %d, %d, '2024.1', %d, now(), now()) RETURNING id")
				.formatted(student, curriculum, status));
	}

	private long studentTerm(long enrollment, String term) {
		return id(("INSERT INTO student_terms (enrollment_id, term, status, created_at, updated_at) "
				+ "VALUES (%d, '%s', 1, now(), now()) RETURNING id").formatted(enrollment, term));
	}

	private void attempt(long term) {
		jdbc.update("INSERT INTO attempts (student_term_id, component_id, result, source, created_at, updated_at) "
				+ "VALUES (?, ?, 0, 0, now(), now())", term, calculo);
	}

	private int count(String table) {
		return jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
	}

	private long id(String sql) {
		return jdbc.queryForObject(sql, Long.class);
	}
}
