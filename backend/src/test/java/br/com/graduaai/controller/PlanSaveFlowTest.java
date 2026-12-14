package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import br.com.graduaai.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, PlanSaveFlowTest.FixedClock.class })
class PlanSaveFlowTest {
	private static final String COURSE = "ufc-pici-ciencia-de-dados";

	@TestConfiguration(proxyBeanMethods = false)
	static class FixedClock {
		// Hoje = 14/12/2026: o plano começa em 2027.1 e o último semestre terminado é 2026.2.
		@Bean
		@Primary
		Clock fixedClock() {
			return Clock.fixed(Instant.parse("2026-12-14T12:00:00Z"), ZoneId.of("America/Fortaleza"));
		}
	}

	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;

	Cookie session;
	String email;

	@BeforeEach
	void login() throws Exception {
		email = "aluno-" + UUID.randomUUID() + "@exemplo.com";
		session = signup(email);
	}

	@Test
	void shouldPutEachDoneComponentInItsSuggestedTerm() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2024.1", "\"CK0001\",\"CK0002\"", "{\"CK0003\":40}").andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id.toString()))
				.andExpect(jsonPath("$.created").value(true));

		assertThat(history(id)).containsExactly("2024.1 CK0001 0", "2024.2 CK0002 0", "2026.2 CK0003 0 40");
		assertThat(jdbc.queryForObject("SELECT st.status FROM student_terms st JOIN enrollments e ON e.id = st.enrollment_id "
				+ "JOIN plans p ON p.enrollment_id = e.id WHERE p.public_id = ? LIMIT 1", Integer.class, id)).isEqualTo(1);
	}

	@Test
	void shouldNeverPutAComponentAfterTheLastFinishedTerm() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2026.2", "\"CK0002\"", "{}").andExpect(status().isOk());
		assertThat(history(id)).containsExactly("2026.2 CK0002 0");
	}

	@Test
	void shouldCreditWhatAFreshmanMarksInTheEntryTerm() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2027.1", "\"CK0001\"", "{}").andExpect(status().isOk());
		assertThat(history(id)).containsExactly("2027.1 CK0001 3");
	}

	@Test
	void shouldRejectAnEntryAfterTheNextTerm() throws Exception {
		save(UUID.randomUUID(), "2027.2", "", "{}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.entry.future"));
	}

	@Test
	void shouldRejectAComponentOutsideTheCurriculum() throws Exception {
		save(UUID.randomUUID(), "2024.1", "\"XX9999\"", "{}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.component.unknown"));
	}

	@Test
	void shouldUpdateInsteadOfDuplicatingWhenSavedAgain() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2024.1", "\"CK0001\",\"CK0002\"", "{}").andExpect(status().isOk());
		save(id, "2024.1", "\"CK0001\"", "{}").andExpect(status().isOk()).andExpect(jsonPath("$.created").value(false));

		assertThat(history(id)).containsExactly("2024.1 CK0001 0");
		assertThat(count("SELECT count(*) FROM enrollments e JOIN students s ON s.id = e.student_id "
				+ "JOIN users u ON u.id = s.user_id WHERE u.email = ?")).isEqualTo(1);
	}

	@Test
	void shouldKeepOnlyTheAdjustmentsOfPendingComponents() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2024.1", "", "{}").andExpect(status().isOk());
		adjust(id, "CK0001");
		adjust(id, "CK0002");
		save(id, "2024.1", "\"CK0001\"", "{}").andExpect(status().isOk());

		assertThat(jdbc.queryForList("SELECT c.code FROM plan_adjustments a JOIN plans p ON p.id = a.plan_id "
				+ "JOIN curricular_components c ON c.id = a.component_id WHERE p.public_id = ?", String.class, id))
				.containsExactly("CK0002");
	}

	@Test
	void shouldRefuseAnIdThatBelongsToAnotherStudent() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2024.1", "", "{}").andExpect(status().isOk());
		session = signup("outro-" + UUID.randomUUID() + "@exemplo.com");
		save(id, "2024.1", "", "{}").andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("plan.id-taken"));
	}

	@Test
	void shouldAskBeforeReplacingACourseAlreadyPlanned() throws Exception {
		var first = UUID.randomUUID();
		save(first, "2024.1", "\"CK0001\"", "{}").andExpect(status().isOk());
		var second = UUID.randomUUID();
		save(second, "2025.1", "", "{}").andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("plan.curriculum-exists"));

		mvc.perform(put("/api/v1/me/plans/" + second + "?replace=true").with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(body("2025.1", "", "{}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(first.toString()))
				.andExpect(jsonPath("$.created").value(false));
		assertThat(history(first)).isEmpty();
	}

	@Test
	void shouldLimitTheActiveCourses() throws Exception {
		long student = jdbc.queryForObject("SELECT s.id FROM students s JOIN users u ON u.id = s.user_id WHERE u.email = ?",
				Long.class, email);
		for (int i = 0; i < 3; i++) {
			long curriculum = jdbc.queryForObject("INSERT INTO curricula (course_id, code, total_min_hours, mandatory_hours, "
					+ "elective_min_hours, activity_hours, min_semesters, max_semesters, standard_semesters) "
					+ "SELECT id, '19" + (10 + i) + ".' || (floor(random() * 2) + 1)::int, 1, 1, 0, 0, 1, 1, 1 FROM courses "
					+ "WHERE slug = ? RETURNING id", Long.class, COURSE);
			jdbc.update("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, status, created_at, "
					+ "updated_at) VALUES (gen_random_uuid(), ?, ?, '2024.1', 0, now(), now())", student, curriculum);
		}
		save(UUID.randomUUID(), "2024.1", "", "{}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.limit"));
	}

	@Test
	void shouldCloseACourse() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2024.1", "", "{}").andExpect(status().isOk());
		mvc.perform(post("/api/v1/me/plans/" + id + "/close").with(csrf()).cookie(session))
				.andExpect(status().isNoContent());

		assertThat(jdbc.queryForObject("SELECT e.status FROM enrollments e JOIN plans p ON p.enrollment_id = e.id "
				+ "WHERE p.public_id = ?", Integer.class, id)).isEqualTo(2);
		mvc.perform(post("/api/v1/me/plans/" + id + "/close").with(csrf()).cookie(session))
				.andExpect(status().isNotFound());
		save(UUID.randomUUID(), "2024.1", "", "{}").andExpect(status().isOk());
	}

	@Test
	void shouldReplaceOnlyTheHistory() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2024.1", "\"CK0001\",\"CK0002\"", "{}").andExpect(status().isOk());
		adjust(id, "CK0002");
		adjust(id, "CK0004");

		saveHistory(id, "\"CK0002\"", "{\"CK0003\":40}").andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id.toString()))
				.andExpect(jsonPath("$.done[0]").value("CK0002"));

		assertThat(history(id)).containsExactly("2024.2 CK0002 0", "2026.2 CK0003 0 40");
		assertThat(jdbc.queryForObject("SELECT max_hours_per_term FROM plans WHERE public_id = ?", Integer.class, id))
				.isEqualTo(256);
		assertThat(jdbc.queryForList("SELECT c.code FROM plan_adjustments a JOIN plans p ON p.id = a.plan_id "
				+ "JOIN curricular_components c ON c.id = a.component_id WHERE p.public_id = ?", String.class, id))
				.containsExactly("CK0004");
	}

	@Test
	void shouldNotChangeTheHistoryOfAnotherStudent() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2024.1", "\"CK0001\"", "{}").andExpect(status().isOk());
		session = signup("outro-" + UUID.randomUUID() + "@exemplo.com");
		saveHistory(id, "", "{}").andExpect(status().isNotFound());
		assertThat(history(id)).containsExactly("2024.1 CK0001 0");
	}

	@Test
	void shouldRejectAHistoryComponentOutsideTheCurriculum() throws Exception {
		var id = UUID.randomUUID();
		save(id, "2024.1", "", "{}").andExpect(status().isOk());
		saveHistory(id, "\"XX9999\"", "{}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.component.unknown"));
	}

	@Test
	void shouldRequireLogin() throws Exception {
		mvc.perform(put("/api/v1/me/plans/" + UUID.randomUUID()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content(body("2024.1", "", "{}"))).andExpect(status().isUnauthorized());
	}

	private ResultActions save(UUID id, String entry, String done, String hours) throws Exception {
		return mvc.perform(put("/api/v1/me/plans/" + id).with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(body(entry, done, hours)));
	}

	private ResultActions saveHistory(UUID id, String done, String hours) throws Exception {
		return mvc.perform(put("/api/v1/me/plans/" + id + "/history").with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"done\":[%s],\"activityHours\":%s}".formatted(done, hours)));
	}

	private static String body(String entry, String done, String hours) {
		return "{\"course\":\"%s\",\"curriculum\":\"2024.1\",\"entry\":\"%s\",\"done\":[%s],\"activityHours\":%s,\"maxHours\":256}"
				.formatted(COURSE, entry, done, hours);
	}

	private void adjust(UUID plan, String code) {
		jdbc.update("INSERT INTO plan_adjustments (plan_id, component_id, kind, created_at) SELECT p.id, c.id, 2, now() "
				+ "FROM plans p, curricular_components c WHERE p.public_id = ? AND c.code = ?", plan, code);
	}

	private List<String> history(UUID plan) {
		return jdbc.queryForList("SELECT st.term || ' ' || c.code || ' ' || a.result || coalesce(' ' || a.hours, '') "
				+ "FROM attempts a JOIN student_terms st ON st.id = a.student_term_id "
				+ "JOIN plans p ON p.enrollment_id = st.enrollment_id "
				+ "JOIN curricular_components c ON c.id = a.component_id "
				+ "WHERE p.public_id = ? ORDER BY st.term, c.code", String.class, plan);
	}

	private int count(String sql) {
		return jdbc.queryForObject(sql, Integer.class, email);
	}

	private Cookie signup(String address) throws Exception {
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"%s\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(address)))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}
}
