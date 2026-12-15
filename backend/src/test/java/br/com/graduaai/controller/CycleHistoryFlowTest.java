package br.com.graduaai.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

// "Seu histórico" troca só o histórico inicial; os semestres do ciclo ficam (spec B1, seção 8).
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, CycleReadFlowTest.Clocks.class })
class CycleHistoryFlowTest {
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
		session = mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}

	@Test
	void shouldKeepACompletedCycleTerm() throws Exception {
		plan = new Drafts(mvc).saved(session, "2024.1", "\"CK0001\"", "{}");
		send("terms/2027.1/enrollment", "{\"codes\":[\"CK0002\"]}").andExpect(status().isOk());
		clock.set("2027-07-02");
		send("terms/2027.1/results", "{\"results\":{\"CK0002\":\"passed\"}}").andExpect(status().isOk());

		history("{\"done\":[\"CK0001\",\"CK0002\",\"CK0004\"],\"activityHours\":{}}").andExpect(status().isOk());
		read().andExpect(jsonPath("$.cycle.terms[0].status").value("completed"))
				.andExpect(jsonPath("$.cycle.terms[0].components[0].code").value("CK0002"))
				.andExpect(jsonPath("$.done", containsInAnyOrder("CK0001", "CK0002", "CK0004")));
	}

	@Test
	void shouldKeepAnOngoingAndALockedTerm() throws Exception {
		plan = new Drafts(mvc).saved(session, "2024.1", "", "{}");
		send("terms/2027.1/enrollment", "{\"skip\":true}").andExpect(status().isOk());
		history("{\"done\":[\"CK0001\"],\"activityHours\":{}}").andExpect(status().isOk());
		read().andExpect(jsonPath("$.cycle.terms[0].status").value("locked"));

		clock.set("2027-08-10");
		send("terms/2027.2/enrollment", "{\"codes\":[\"CK0002\"]}").andExpect(status().isOk());
		history("{\"done\":[\"CK0001\",\"CK0004\"],\"activityHours\":{}}").andExpect(status().isOk());
		read().andExpect(jsonPath("$.cycle.terms.length()").value(2))
				.andExpect(jsonPath("$.cycle.terms[1].status").value("in_progress"));
	}

	@Test
	void shouldRejectAHistoryThatCannotEndBeforeTheCycle() throws Exception {
		plan = new Drafts(mvc).saved(session, "2027.1", "", "{}");
		send("terms/2027.1/enrollment", "{\"codes\":[\"CK0001\"]}").andExpect(status().isOk());
		history("{\"done\":[\"CK0004\"],\"activityHours\":{}}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("cycle.history.overlap"));
	}

	private ResultActions history(String body) throws Exception {
		return send("history", body);
	}

	private ResultActions read() throws Exception {
		return mvc.perform(get("/api/v1/me/plans/" + plan).cookie(session)).andExpect(status().isOk());
	}

	private ResultActions send(String path, String body) throws Exception {
		return mvc.perform(put("/api/v1/me/plans/" + plan + "/" + path).with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(body));
	}
}
