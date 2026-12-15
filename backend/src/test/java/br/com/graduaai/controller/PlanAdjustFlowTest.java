package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

// Hoje = 20/12/2026 (relógio fixo): o plano começa em 2027.1. Sem nada feito: CK0001 em 2027.1, CK0002 em 2027.2.
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, PlanSaveFlowTest.FixedClock.class })
class PlanAdjustFlowTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;

	Cookie session;
	UUID id;

	@BeforeEach
	void plan() throws Exception {
		session = mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
		id = new Drafts(mvc).saved(session, "2024.1", "", "{}");
	}

	@Test
	void shouldDeferAComponentToALaterTerm() throws Exception {
		adjust("CK0001", "defer", "2027.2").andExpect(status().isOk())
				.andExpect(jsonPath("$.adjustments[0].kind").value("defer"))
				.andExpect(jsonPath("$.plan.terms[?(@.label == '2027.1')].components[*].code").value(not(hasItem("CK0001"))))
				.andExpect(jsonPath("$.plan.terms[?(@.label == '2027.2')].components[*].code").value(hasItem("CK0001")));
	}

	@Test
	void shouldPinAComponentInATerm() throws Exception {
		adjust("CK0001", "pin", "2027.2").andExpect(status().isOk())
				.andExpect(jsonPath("$.plan.terms[?(@.label == '2027.2')].components[*].code").value(hasItem("CK0001")));
	}

	@Test
	void shouldPinEvenBeforeThePrerequisites() throws Exception {
		// CK0002 exige CK0001, que ainda não foi feita: quem decide é o aluno (spec A3, decisão 4).
		adjust("CK0002", "pin", "2027.1").andExpect(status().isOk())
				.andExpect(jsonPath("$.plan.terms[?(@.label == '2027.1')].components[*].code").value(hasItem("CK0002")));
	}

	@Test
	void shouldDropOnlyElectives() throws Exception {
		adjust("CK0001", "drop", null).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.adjustment.mandatory"));
		adjust("CK0004", "drop", null).andExpect(status().isOk())
				.andExpect(jsonPath("$.adjustments[0].code").value("CK0004"))
				.andExpect(jsonPath("$.adjustments[0].term").doesNotExist());
	}

	@Test
	void shouldRejectAPastTerm() throws Exception {
		adjust("CK0001", "defer", "2026.2").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.adjustment.past"));
	}

	@Test
	void shouldRejectAComponentAlreadyDone() throws Exception {
		mvc.perform(put("/api/v1/me/plans/" + id + "/history").with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content("{\"done\":[\"CK0001\"]}")).andExpect(status().isOk());
		adjust("CK0001", "defer", "2027.2").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.adjustment.done"));
	}

	@Test
	void shouldGoBackToThePlanWithoutTheAdjustment() throws Exception {
		var before = body(mvc.perform(get("/api/v1/me/plans/" + id).cookie(session)));
		adjust("CK0001", "defer", "2027.2");
		var after = body(mvc.perform(delete("/api/v1/me/plans/" + id + "/adjustments/CK0001").with(csrf()).cookie(session))
				.andExpect(status().isOk()));
		assertThat(after).isEqualTo(before);
		mvc.perform(delete("/api/v1/me/plans/" + id + "/adjustments/CK0001").with(csrf()).cookie(session))
				.andExpect(status().isNotFound());
	}

	@Test
	void shouldKeepButIgnoreAnExpiredAdjustment() throws Exception {
		var before = jsonPlan();
		jdbc.update("INSERT INTO plan_adjustments (plan_id, component_id, kind, term, created_at) SELECT p.id, c.id, 1, "
				+ "'2026.1', now() FROM plans p, curricular_components c WHERE p.public_id = ? AND c.code = 'CK0001'", id);
		mvc.perform(get("/api/v1/me/plans/" + id).cookie(session))
				.andExpect(jsonPath("$.adjustments[0].expired").value(true));
		assertThat(jsonPlan()).isEqualTo(before);
	}

	private ResultActions adjust(String code, String kind, String term) throws Exception {
		var content = term == null ? "{\"kind\":\"%s\"}".formatted(kind) : "{\"kind\":\"%s\",\"term\":\"%s\"}".formatted(kind, term);
		return mvc.perform(put("/api/v1/me/plans/" + id + "/adjustments/" + code).with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(content));
	}

	private String jsonPlan() throws Exception {
		var body = body(mvc.perform(get("/api/v1/me/plans/" + id).cookie(session)));
		return body.substring(body.indexOf("\"plan\":"));
	}

	private static String body(ResultActions result) throws Exception {
		return result.andReturn().getResponse().getContentAsString();
	}
}
