package br.com.graduaai.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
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

// Matrícula em 2027.1 feita em 20/02/2027; o "Como foi?" responde em 02/07/2027, a 13 dias do fim aproximado.
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, CycleReadFlowTest.Clocks.class })
class CycleResultsFlowTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	CycleReadFlowTest.MovableClock clock;

	Cookie session;
	UUID plan;

	@BeforeEach
	void enrolled() throws Exception {
		clock.set("2027-02-20");
		jdbc.update("DELETE FROM academic_terms");
		session = mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
		plan = new Drafts(mvc).saved(session, "2024.1", "", "{}");
		send("enrollment", "2027.1", "{\"codes\":[\"CK0001\",\"CK0003\"]}").andExpect(status().isOk());
		clock.set("2027-07-02");
	}

	@Test
	void shouldCompleteTheTermAndTakeThePassedOutOfThePlan() throws Exception {
		results("{\"results\":{\"CK0001\":\"passed\",\"CK0003\":\"passed\"},\"activityHours\":{\"CK0003\":40}}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.graduationBefore").exists())
				.andExpect(jsonPath("$.plan.done", hasItem("CK0001")))
				.andExpect(jsonPath("$.plan.activityHours.CK0003").value(40))
				.andExpect(jsonPath("$.plan.cycle.terms[0].status").value("completed"))
				.andExpect(jsonPath("$.plan.cycle.pending").doesNotExist())
				.andExpect(jsonPath("$.plan.plan.terms[*].components[*].code", not(hasItem("CK0001"))));
	}

	@Test
	void shouldBringAFailedComponentBackAndMoveTheGraduation() throws Exception {
		results("{\"results\":{\"CK0001\":\"failed\",\"CK0003\":\"withdrawn\"}}").andExpect(status().isOk())
				.andExpect(jsonPath("$.plan.plan.terms[0].components[*].code", hasItem("CK0001")))
				.andExpect(jsonPath("$.plan.done", not(hasItem("CK0001"))));
	}

	@Test
	void shouldLetTheStudentCorrectTheResultsLater() throws Exception {
		results("{\"results\":{\"CK0001\":\"passed\",\"CK0003\":\"passed\"}}").andExpect(status().isOk());
		results("{\"results\":{\"CK0001\":\"failed\",\"CK0003\":\"passed\"}}").andExpect(status().isOk())
				.andExpect(jsonPath("$.plan.done", not(hasItem("CK0001"))))
				.andExpect(jsonPath("$.plan.cycle.terms[0].status").value("completed"));
	}

	@Test
	void shouldRequireAResultForEveryComponent() throws Exception {
		results("{\"results\":{\"CK0001\":\"passed\"}}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("cycle.results.missing"));
	}

	@Test
	void shouldOnlyTakeResultsOfAStartedTerm() throws Exception {
		send("results", "2027.2", "{\"results\":{}}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("cycle.results.not-started"));
	}

	private ResultActions results(String body) throws Exception {
		return send("results", "2027.1", body);
	}

	private ResultActions send(String step, String term, String body) throws Exception {
		return mvc.perform(put("/api/v1/me/plans/" + plan + "/terms/" + term + "/" + step).with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(body));
	}
}
