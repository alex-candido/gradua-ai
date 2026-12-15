package br.com.graduaai.controller;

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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import br.com.graduaai.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;

// No cenário só se mexe no futuro (spec C1, seção 4): ciclo, histórico e semana são do principal.
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, CycleReadFlowTest.Clocks.class })
class PlanScenarioCycleFlowTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	CycleReadFlowTest.MovableClock clock;

	Cookie session;
	UUID main;
	UUID scenario;

	@BeforeEach
	void plans() throws Exception {
		clock.set("2027-02-20");
		jdbc.update("DELETE FROM academic_terms");
		session = signup();
		main = new Drafts(mvc).saved(session, "2024.1", "", "{}");
		var body = send(post("/api/v1/me/plans/" + main + "/scenarios"), "{}").andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		scenario = UUID.fromString(body.replaceAll("(?s).*?\"id\":\"([^\"]+)\".*", "$1"));
	}

	@Test
	void shouldShowTheCycleOfTheMainWithoutItsPendingStep() throws Exception {
		mvc.perform(get("/api/v1/me/plans/" + main).cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.cycle.pending").value("enroll"));
		mvc.perform(get("/api/v1/me/plans/" + scenario).cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.cycle.current.term").value("2027.1"))
				.andExpect(jsonPath("$.cycle.pending").doesNotExist());
	}

	@Test
	void shouldKeepTheCycleTheHistoryAndTheWeekInTheMain() throws Exception {
		var base = "/api/v1/me/plans/" + scenario;
		rejected(send(put(base + "/terms/2027.1/enrollment"), "{\"codes\":[\"CK0001\"]}"));
		rejected(send(put(base + "/terms/2027.1/results"), "{\"results\":{\"CK0001\":\"passed\"}}"));
		rejected(send(put(base + "/history"), "{\"done\":[\"CK0001\"]}"));
		rejected(mvc.perform(get(base + "/week").cookie(session)));
		rejected(send(put(base + "/week/CK0001"), "{\"meetings\":[]}"));
		rejected(send(put(base + "/week"), "{\"courses\":[]}"));
		rejected(mvc.perform(get(base + "/week.ics").cookie(session)));
	}

	@Test
	void shouldStillRecordTheCycleInTheMain() throws Exception {
		send(put("/api/v1/me/plans/" + main + "/terms/2027.1/enrollment"), "{\"codes\":[\"CK0001\"]}")
				.andExpect(status().isOk());
	}

	private static void rejected(ResultActions result) throws Exception {
		result.andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("plan.scenario.cycle"));
	}

	private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
		return mvc.perform(request.with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private Cookie signup() throws Exception {
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}
}
