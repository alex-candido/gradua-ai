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

	@TestConfiguration(proxyBeanMethods = false)
	static class FixedClock {
		// Hoje = 20/12/2026, entre 2026.2 e 2027.1 (datas aproximadas): o plano começa em 2027.1 e o último semestre terminado é 2026.2.
		@Bean
		@Primary
		Clock fixedClock() {
			return Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneId.of("America/Fortaleza"));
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
		var id = save("2024.1", "\"CK0001\",\"CK0002\"", "{\"CK0003\":40}");

		assertThat(history(id)).containsExactly("2024.1 CK0001 0", "2024.2 CK0002 0", "2026.2 CK0003 0 40");
		assertThat(jdbc.queryForObject("SELECT st.status FROM student_terms st JOIN enrollments e ON e.id = st.enrollment_id "
				+ "JOIN plans p ON p.enrollment_id = e.id WHERE p.public_id = ? LIMIT 1", Integer.class, id)).isEqualTo(1);
	}

	@Test
	void shouldNeverPutAComponentAfterTheLastFinishedTerm() throws Exception {
		var id = save("2026.2", "\"CK0002\"", "{}");
		assertThat(history(id)).containsExactly("2026.2 CK0002 0");
	}

	@Test
	void shouldCreditWhatAFreshmanMarksInTheEntryTerm() throws Exception {
		var id = save("2027.1", "\"CK0001\"", "{}");
		assertThat(history(id)).containsExactly("2027.1 CK0001 3");
	}

	@Test
	void shouldCloseACourse() throws Exception {
		var id = save("2024.1", "", "{}");
		mvc.perform(post("/api/v1/me/plans/" + id + "/close").with(csrf()).cookie(session))
				.andExpect(status().isNoContent());

		assertThat(jdbc.queryForObject("SELECT e.status FROM enrollments e JOIN plans p ON p.enrollment_id = e.id "
				+ "WHERE p.public_id = ?", Integer.class, id)).isEqualTo(2);
		mvc.perform(post("/api/v1/me/plans/" + id + "/close").with(csrf()).cookie(session))
				.andExpect(status().isNotFound());
		save("2024.1", "", "{}");
	}

	@Test
	void shouldReplaceOnlyTheHistory() throws Exception {
		var id = save("2024.1", "\"CK0001\",\"CK0002\"", "{}");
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
		var id = save("2024.1", "\"CK0001\"", "{}");
		session = signup("outro-" + UUID.randomUUID() + "@exemplo.com");
		saveHistory(id, "", "{}").andExpect(status().isNotFound());
		assertThat(history(id)).containsExactly("2024.1 CK0001 0");
	}

	@Test
	void shouldRejectAHistoryComponentOutsideTheCurriculum() throws Exception {
		var id = save("2024.1", "", "{}");
		saveHistory(id, "\"XX9999\"", "{}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.component.unknown"));
	}

	@Test
	void shouldRequireLogin() throws Exception {
		mvc.perform(put("/api/v1/me/plans/" + UUID.randomUUID() + "/history").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"done\":[]}")).andExpect(status().isUnauthorized());
	}

	private UUID save(String entry, String done, String hours) throws Exception {
		return new Drafts(mvc).saved(session, entry, done, hours);
	}

	private ResultActions saveHistory(UUID id, String done, String hours) throws Exception {
		return mvc.perform(put("/api/v1/me/plans/" + id + "/history").with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"done\":[%s],\"activityHours\":%s}".formatted(done, hours)));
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

	private Cookie signup(String address) throws Exception {
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"%s\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(address)))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}
}
