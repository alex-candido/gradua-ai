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

// Horários da semana (B2): class_slots, class_meetings e attempts.teacher.
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class ScheduleSchemaTest {
	@Autowired
	JdbcTemplate jdbc;

	long attempt;

	@BeforeEach
	void data() {
		long institution = id("INSERT INTO institutions (slug, acronym, name, category, organization, city, state) "
				+ "VALUES ('teste', 'TST', 'Instituição de teste', 0, 0, 'Fortaleza', 'CE') RETURNING id");
		long campus = id(("INSERT INTO campuses (institution_id, slug, name, city, state, country) "
				+ "VALUES (%d, 'pici', 'Pici', 'Fortaleza', 'CE', 'BR') RETURNING id").formatted(institution));
		long course = id(("INSERT INTO courses (campus_id, slug, name, degree, modality, shift) "
				+ "VALUES (%d, 'tst-computacao', 'Curso', 0, 0, 3) RETURNING id").formatted(campus));
		long curriculum = id(("INSERT INTO curricula (course_id, code, total_min_hours, mandatory_hours, elective_min_hours, "
				+ "activity_hours, min_semesters, max_semesters, standard_semesters) "
				+ "VALUES (%d, '2024.1', 3200, 2800, 200, 200, 8, 14, 10) RETURNING id").formatted(course));
		long component = id(("INSERT INTO curricular_components (institution_id, kind, code, name, workload_hours) "
				+ "VALUES (%d, 0, 'CB0001', 'Cálculo I', 96) RETURNING id").formatted(institution));
		long user = id("INSERT INTO users (public_id, email, name, created_at, updated_at) "
				+ "VALUES (gen_random_uuid(), 'ana@exemplo.com', 'Ana', now(), now()) RETURNING id");
		long student = id("INSERT INTO students (user_id, created_at, updated_at) VALUES (%d, now(), now()) RETURNING id"
				.formatted(user));
		long enrollment = id(("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, status, created_at, updated_at) "
				+ "VALUES (gen_random_uuid(), %d, %d, '2024.1', 0, now(), now()) RETURNING id").formatted(student, curriculum));
		long term = id(("INSERT INTO student_terms (enrollment_id, term, status, created_at, updated_at) "
				+ "VALUES (%d, '2027.1', 0, now(), now()) RETURNING id").formatted(enrollment));
		attempt = id(("INSERT INTO attempts (student_term_id, component_id, source, teacher, created_at, updated_at) "
				+ "VALUES (%d, %d, 3, 'Prof. Ana Lima', now(), now()) RETURNING id").formatted(term, component));
	}

	@Test
	void shouldStoreAMeetingWithRoomAndTheTeacherOnTheAttempt() {
		meeting(1, "08:00", "10:00");
		assertThat(jdbc.queryForObject("SELECT room FROM class_meetings", String.class)).isEqualTo("Bloco 910, sala 3");
		assertThat(jdbc.queryForObject("SELECT teacher FROM attempts", String.class)).isEqualTo("Prof. Ana Lima");
	}

	@Test
	void shouldRejectAWeekdayBeforeMonday() {
		assertThatThrownBy(() -> meeting(0, "08:00", "10:00")).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectAWeekdayAfterSaturday() {
		assertThatThrownBy(() -> meeting(7, "08:00", "10:00")).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectAMeetingThatEndsBeforeItStarts() {
		assertThatThrownBy(() -> meeting(2, "10:00", "10:00")).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldDeleteTheMeetingsWithTheAttempt() {
		meeting(1, "08:00", "10:00");
		meeting(3, "08:00", "10:00");
		jdbc.update("DELETE FROM attempts WHERE id = ?", attempt);
		assertThat(jdbc.queryForObject("SELECT count(*) FROM class_meetings", Integer.class)).isZero();
	}

	@Test
	void shouldBringTheUfcSlots() {
		assertThat(jdbc.queryForObject("SELECT count(*) FROM class_slots s JOIN institutions i ON i.id = s.institution_id "
				+ "WHERE i.slug = 'ufc'", Integer.class)).isEqualTo(15);
	}

	@Test
	void shouldRejectAnUnknownShift() {
		assertThatThrownBy(() -> slot(3, 1)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectASlotAfterTheSixth() {
		assertThatThrownBy(() -> slot(0, 7)).isInstanceOf(DataIntegrityViolationException.class);
	}

	private void slot(int shift, int slot) {
		jdbc.update("INSERT INTO class_slots (institution_id, shift, slot, starts_at, ends_at, created_at, updated_at) "
				+ "SELECT id, ?, ?, '08:00', '09:00', now(), now() FROM institutions WHERE slug = 'teste'", shift, slot);
	}

	private void meeting(int weekday, String startsAt, String endsAt) {
		jdbc.update("INSERT INTO class_meetings (attempt_id, weekday, starts_at, ends_at, room, created_at, updated_at) "
				+ "VALUES (?, ?, ?::time, ?::time, 'Bloco 910, sala 3', now(), now())", attempt, weekday, startsAt, endsAt);
	}

	private long id(String sql) {
		return jdbc.queryForObject(sql, Long.class);
	}
}
