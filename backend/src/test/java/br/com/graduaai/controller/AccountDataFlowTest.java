package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
import br.com.graduaai.dto.DeleteAccountRequest;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.service.AccountDataService;
import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, PlanSaveFlowTest.FixedClock.class })
class AccountDataFlowTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	AccountDataService accountData;

	Cookie session;
	String email;
	UUID plan;

	@BeforeEach
	void account() throws Exception {
		email = "aluno-" + UUID.randomUUID() + "@exemplo.com";
		session = mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"%s\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(email)))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
		plan = UUID.randomUUID();
		mvc.perform(put("/api/v1/me/plans/" + plan).with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON)
				.content("{\"course\":\"ufc-pici-ciencia-de-dados\",\"curriculum\":\"2024.1\",\"entry\":\"2024.1\",\"done\":[\"CK0001\"]}"))
				.andExpect(status().isOk());
		mvc.perform(put("/api/v1/me/plans/" + plan + "/adjustments/CK0004").with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content("{\"kind\":\"drop\"}")).andExpect(status().isOk());
	}

	@Test
	void shouldExportWhatTheStudentToldWithoutSecrets() throws Exception {
		var body = mvc.perform(get("/api/v1/me/export").cookie(session)).andExpect(status().isOk())
				.andExpect(header().string("Content-Disposition", "attachment; filename=\"gradua-ai-meus-dados.json\""))
				.andReturn().getResponse().getContentAsString();

		assertThat(body).contains(email, "Termos de uso", "Ciência de Dados", "\"term\":\"2024.1\"", "Cálculo I",
				plan.toString(), "Tirar do plano");
		assertThat(body).doesNotContain("password", "$2a$", "token");
	}

	@Test
	void shouldKeepTheAccountWhenThePasswordIsWrong() throws Exception {
		delete("{\"password\":\"errada\"}").andExpect(status().isForbidden());
		assertThat(users()).isEqualTo(1);
	}

	@Test
	void shouldDeleteEverythingAndEndTheSession() throws Exception {
		long user = jdbc.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, email);
		delete("{\"password\":\"senha-forte-1\"}").andExpect(status().isNoContent());

		assertThat(users()).isZero();
		assertThat(jdbc.queryForObject("SELECT count(*) FROM plans WHERE public_id = ?", Integer.class, plan)).isZero();
		assertThat(jdbc.queryForObject("SELECT count(*) FROM students WHERE user_id = ?", Integer.class, user)).isZero();
		assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_entries WHERE action = 'account.deleted' "
				+ "AND user_id IS NULL AND details::text NOT LIKE ?", Integer.class, "%" + email + "%")).isPositive();
		mvc.perform(get("/api/v1/me").cookie(session)).andExpect(status().isUnauthorized());
	}

	@Test
	void shouldAskGoogleOnlyAccountsToTypeTheWord() {
		long user = jdbc.queryForObject("INSERT INTO users (public_id, email, name, created_at, updated_at) VALUES "
				+ "(gen_random_uuid(), ?, 'Bia', now(), now()) RETURNING id", Long.class, "google-" + email);
		assertThatThrownBy(() -> accountData.delete(user, new DeleteAccountRequest(null, "excluir")))
				.isInstanceOf(BusinessException.class).hasMessage("account.delete.confirmation");
		accountData.delete(user, new DeleteAccountRequest(null, "EXCLUIR"));
		assertThat(jdbc.queryForObject("SELECT count(*) FROM users WHERE id = ?", Integer.class, user)).isZero();
	}

	private ResultActions delete(String content) throws Exception {
		return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/me")
				.with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON).content(content));
	}

	private int users() {
		return jdbc.queryForObject("SELECT count(*) FROM users WHERE email = ?", Integer.class, email);
	}
}
