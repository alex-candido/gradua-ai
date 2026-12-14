package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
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

import br.com.graduaai.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, PlanSaveFlowTest.FixedClock.class })
class PlanReadFlowTest {
	private static final String COURSE = "ufc-pici-ciencia-de-dados";

	@Autowired
	MockMvc mvc;
	@Autowired
	ObjectMapper json;

	Cookie session;

	@BeforeEach
	void login() throws Exception {
		session = signup();
	}

	@Test
	void shouldCalculateLikeThePublicPlanWithTheSameData() throws Exception {
		var id = save("\"CK0001\"", "{\"CK0003\":40}");
		var mine = json.readTree(body(mvc.perform(get("/api/v1/me/plans/" + id).cookie(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.done[0]").value("CK0001"))
				.andExpect(jsonPath("$.activityHours.CK0003").value(40))
				.andExpect(jsonPath("$.entry").value("2024.1"))
				.andExpect(jsonPath("$.institutionSlug").value("ufc"))));
		var open = json.readTree(body(mvc.perform(get("/api/v1/courses/" + COURSE
				+ "/plan?curriculum=2024.1&done=CK0001&h.CK0003=40&hours=256"))));

		assertThat(mine.get("plan")).isEqualTo(open);
	}

	@Test
	void shouldListOnlyActiveCourses() throws Exception {
		var id = save("\"CK0001\"", "{}");
		mvc.perform(get("/api/v1/me/plans").cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(id.toString()))
				.andExpect(jsonPath("$[0].institution").value("UFC"))
				.andExpect(jsonPath("$[0].graduation").isNotEmpty());

		mvc.perform(post("/api/v1/me/plans/" + id + "/close").with(csrf()).cookie(session));
		mvc.perform(get("/api/v1/me/plans").cookie(session)).andExpect(jsonPath("$.length()").value(0));
		mvc.perform(get("/api/v1/me/plans/" + id).cookie(session)).andExpect(status().isNotFound());
	}

	@Test
	void shouldChangeAndKeepThePreferences() throws Exception {
		var id = save("", "{}");
		preferences(id, "{\"maxHours\":128,\"maxCourses\":2}").andExpect(status().isOk())
				.andExpect(jsonPath("$.maxHours").value(128))
				.andExpect(jsonPath("$.plan.maxHoursPerTerm").value(128));
		mvc.perform(get("/api/v1/me/plans/" + id).cookie(session))
				.andExpect(jsonPath("$.maxCourses").value(2));
	}

	@Test
	void shouldRejectATrackFromAnotherCurriculum() throws Exception {
		preferences(save("", "{}"), "{\"track\":\"nao-existe\"}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.track.unknown"));
	}

	@Test
	void shouldHideThePlanOfAnotherStudent() throws Exception {
		var id = save("", "{}");
		session = signup();
		mvc.perform(get("/api/v1/me/plans/" + id).cookie(session)).andExpect(status().isNotFound());
	}

	@Test
	void shouldRequireLogin() throws Exception {
		mvc.perform(get("/api/v1/me/plans")).andExpect(status().isUnauthorized());
	}

	private UUID save(String done, String hours) throws Exception {
		var id = UUID.randomUUID();
		mvc.perform(put("/api/v1/me/plans/" + id).with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON)
				.content("{\"course\":\"%s\",\"curriculum\":\"2024.1\",\"entry\":\"2024.1\",\"done\":[%s],\"activityHours\":%s,\"maxHours\":256}"
						.formatted(COURSE, done, hours)))
				.andExpect(status().isOk());
		return id;
	}

	private ResultActions preferences(UUID id, String content) throws Exception {
		return mvc.perform(patch("/api/v1/me/plans/" + id).with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(content));
	}

	private static String body(ResultActions result) throws Exception {
		return result.andReturn().getResponse().getContentAsString();
	}

	private Cookie signup() throws Exception {
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}
}
