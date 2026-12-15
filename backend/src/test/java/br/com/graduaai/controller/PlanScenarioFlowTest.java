package br.com.graduaai.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import br.com.graduaai.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;

// E se? (spec C1, seção 4). Curso de teste: CK0001 e CK0002 obrigatórias (CK0002 exige CK0001), CK0003 estágio,
// CK0004 optativa; hoje = 14/12/2026, o plano começa em 2027.1.
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, PlanSaveFlowTest.FixedClock.class })
class PlanScenarioFlowTest {
	@Autowired
	MockMvc mvc;

	Cookie session;
	UUID main;

	@BeforeEach
	void plan() throws Exception {
		session = signup();
		main = new Drafts(mvc).saved(session, "2024.1", "\"CK0001\"", "{}");
	}

	@Test
	void shouldCopyThePreferencesAndTheAdjustments() throws Exception {
		send(patch("/api/v1/me/plans/" + main), "{\"maxHours\":192}").andExpect(status().isOk());
		send(put("/api/v1/me/plans/" + main + "/adjustments/CK0002"), "{\"kind\":\"defer\",\"term\":\"2027.2\"}")
				.andExpect(status().isOk());

		create(main, "{}").andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(not(main.toString())))
				.andExpect(jsonPath("$.kind").value("scenario"))
				.andExpect(jsonPath("$.name").value("Cenário 1"))
				.andExpect(jsonPath("$.mainId").value(main.toString()))
				.andExpect(jsonPath("$.maxHours").value(192))
				.andExpect(jsonPath("$.adjustments[0].code").value("CK0002"))
				.andExpect(jsonPath("$.adjustments[0].kind").value("defer"));
	}

	@Test
	void shouldDescribeTheMainPlan() throws Exception {
		mvc.perform(get("/api/v1/me/plans/" + main).cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.kind").value("main"))
				.andExpect(jsonPath("$.name").value("Plano principal"))
				.andExpect(jsonPath("$.mainId").value(main.toString()));
	}

	@Test
	void shouldTakeTheGivenName() throws Exception {
		create(main, "{\"name\":\"E se eu trancar 2027.1\"}").andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("E se eu trancar 2027.1"));
		create(main, "{\"name\":\"" + "x".repeat(101) + "\"}").andExpect(status().isBadRequest());
	}

	@Test
	void shouldAllowFiveScenariosPerCourse() throws Exception {
		for (int n = 1; n <= 5; n++) {
			create(main, "{}").andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Cenário " + n));
		}
		create(main, "{}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("plan.scenario.limit"));
	}

	@Test
	void shouldLeaveTheMainAsItWas() throws Exception {
		var scenario = id(create(main, "{}"));
		send(patch("/api/v1/me/plans/" + scenario), "{\"maxHours\":128}").andExpect(status().isOk());
		send(put("/api/v1/me/plans/" + scenario + "/adjustments/CK0002"), "{\"kind\":\"defer\",\"term\":\"2027.2\"}")
				.andExpect(status().isOk());

		mvc.perform(get("/api/v1/me/plans/" + main).cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.maxHours").value(not(128)))
				.andExpect(jsonPath("$.adjustments").isEmpty());
	}

	@Test
	void shouldShareTheHistoryOfTheCourse() throws Exception {
		var scenario = id(create(main, "{}"));
		send(put("/api/v1/me/plans/" + main + "/history"), "{\"done\":[\"CK0001\",\"CK0002\"]}").andExpect(status().isOk());

		mvc.perform(get("/api/v1/me/plans/" + scenario).cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.done").value(hasItem("CK0002")));
	}

	@Test
	void shouldListTheScenariosButKeepThemOutOfTheCourses() throws Exception {
		var scenario = id(create(main, "{\"name\":\"Mais leve\"}"));

		mvc.perform(get("/api/v1/me/plans/" + main + "/scenarios").cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(scenario.toString()))
				.andExpect(jsonPath("$[0].name").value("Mais leve"))
				.andExpect(jsonPath("$[0].graduation").isNotEmpty())
				.andExpect(jsonPath("$[0].createdAt").isNotEmpty());
		mvc.perform(get("/api/v1/me/plans/" + scenario + "/scenarios").cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));
		mvc.perform(get("/api/v1/me/plans").cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(main.toString()));
	}

	@Test
	void shouldKeepTheScenariosOfAnotherStudentAway() throws Exception {
		var scenario = id(create(main, "{}"));
		session = signup();
		create(main, "{}").andExpect(status().isNotFound());
		mvc.perform(get("/api/v1/me/plans/" + scenario).cookie(session)).andExpect(status().isNotFound());
		mvc.perform(get("/api/v1/me/plans/" + main + "/scenarios").cookie(session)).andExpect(status().isNotFound());
	}

	private ResultActions create(UUID plan, String body) throws Exception {
		return send(post("/api/v1/me/plans/" + plan + "/scenarios"), body);
	}

	private ResultActions send(MockHttpServletRequestBuilder request, String body)
			throws Exception {
		return mvc.perform(request.with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private static UUID id(ResultActions created) throws Exception {
		var body = created.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return UUID.fromString(body.replaceAll("(?s).*?\"id\":\"([^\"]+)\".*", "$1"));
	}

	private Cookie signup() throws Exception {
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}
}
