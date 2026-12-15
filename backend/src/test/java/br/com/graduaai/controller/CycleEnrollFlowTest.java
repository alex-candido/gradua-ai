package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import br.com.graduaai.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;

// Hoje = 20/02/2027: 2027.1 (aproximado, 01/03 a 15/07) é o semestre atual, a 9 dias do início.
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, CycleReadFlowTest.Clocks.class })
class CycleEnrollFlowTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	CycleReadFlowTest.MovableClock clock;

	Cookie session;
	UUID plan;

	@BeforeEach
	void account() throws Exception {
		clock.set("2027-02-20");
		jdbc.update("DELETE FROM academic_terms");
		session = signup();
		plan = new Drafts(mvc).saved(session, "2024.1", "", "{}");
	}

	@Test
	void shouldConfirmTheEnrollmentAndPlanFromTheNextTerm() throws Exception {
		enroll("2027.1", "{\"codes\":[\"CK0001\",\"CK0004\"]}").andExpect(status().isOk())
				.andExpect(jsonPath("$.cycle.terms[0].term").value("2027.1"))
				.andExpect(jsonPath("$.cycle.terms[0].status").value("in_progress"))
				.andExpect(jsonPath("$.cycle.terms[0].components.length()").value(2))
				.andExpect(jsonPath("$.cycle.pending").doesNotExist())
				.andExpect(jsonPath("$.plan.terms[0].label").value("2027.2"));
		assertThat(jdbc.queryForObject("SELECT count(*) FROM attempts a JOIN student_terms st ON st.id = a.student_term_id "
				+ "JOIN plans p ON p.enrollment_id = st.enrollment_id WHERE p.public_id = ? "
				+ "AND a.source = 3 AND a.result IS NULL", Integer.class, plan)).isEqualTo(2);
	}

	@Test
	void shouldLockTheTermWhenTheStudentSkipsIt() throws Exception {
		enroll("2027.1", "{\"skip\":true}").andExpect(status().isOk())
				.andExpect(jsonPath("$.cycle.terms[0].status").value("locked"))
				.andExpect(jsonPath("$.cycle.terms[0].components").isEmpty())
				.andExpect(jsonPath("$.plan.terms[0].label").value("2027.2"));
	}

	@Test
	void shouldReplaceTheOpenAttemptsWhenCorrecting() throws Exception {
		enroll("2027.1", "{\"codes\":[\"CK0001\"]}").andExpect(status().isOk());
		enroll("2027.1", "{\"codes\":[\"CK0004\"]}").andExpect(status().isOk())
				.andExpect(jsonPath("$.cycle.terms[0].components.length()").value(1))
				.andExpect(jsonPath("$.cycle.terms[0].components[0].code").value("CK0004"));
	}

	@Test
	void shouldOnlyEnrollInTheCurrentTerm() throws Exception {
		enroll("2027.2", "{\"codes\":[\"CK0001\"]}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("cycle.enroll.not-current"));
	}

	@Test
	void shouldRejectAComponentOutsideTheCurriculum() throws Exception {
		enroll("2027.1", "{\"codes\":[\"XX9999\"]}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.component.unknown"));
	}

	@Test
	void shouldRejectAComponentAlreadyDone() throws Exception {
		var other = signup();
		var done = new Drafts(mvc).saved(other, "2024.1", "\"CK0001\"", "{}");
		mvc.perform(put("/api/v1/me/plans/" + done + "/terms/2027.1/enrollment").with(csrf()).cookie(other)
				.contentType(MediaType.APPLICATION_JSON).content("{\"codes\":[\"CK0001\"]}"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("cycle.component.done"));
	}

	@Test
	void shouldHideAnotherStudentsPlan() throws Exception {
		mvc.perform(put("/api/v1/me/plans/" + plan + "/terms/2027.1/enrollment").with(csrf()).cookie(signup())
				.contentType(MediaType.APPLICATION_JSON).content("{\"skip\":true}")).andExpect(status().isNotFound());
	}

	private ResultActions enroll(String term, String body) throws Exception {
		return mvc.perform(put("/api/v1/me/plans/" + plan + "/terms/" + term + "/enrollment").with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private Cookie signup() throws Exception {
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}
}
