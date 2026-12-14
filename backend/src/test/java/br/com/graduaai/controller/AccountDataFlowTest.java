package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
		plan = new Drafts(mvc).saved(session, "2024.1", "\"CK0001\"", "{}");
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
		delete("{\"password\":\"errada\"}").andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("account.delete.password"));
		assertThat(archivedAt()).isNull();
	}

	@Test
	void shouldArchiveWithoutDeletingAndEndTheSession() throws Exception {
		long user = jdbc.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, email);
		delete("{\"password\":\"senha-forte-1\"}").andExpect(status().isNoContent());

		assertThat(archivedAt()).isNotNull();
		assertThat(jdbc.queryForObject("SELECT count(*) FROM plans WHERE public_id = ?", Integer.class, plan)).isEqualTo(1);
		assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_entries WHERE action = 'account.archived' AND user_id = ?",
				Integer.class, user)).isEqualTo(1);
		mvc.perform(get("/api/v1/me").cookie(session)).andExpect(status().isUnauthorized());
	}

	@Test
	void shouldLetAnArchivedAccountComeBackByLoggingIn() throws Exception {
		delete("{\"password\":\"senha-forte-1\"}").andExpect(status().isNoContent());
		var again = mvc.perform(post("/api/v1/public/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"%s\",\"password\":\"senha-forte-1\"}".formatted(email)))
				.andExpect(status().isOk()).andReturn().getResponse().getCookie("SESSION");

		mvc.perform(get("/api/v1/me").cookie(again)).andExpect(status().isOk())
				.andExpect(jsonPath("$.deletesAt").value("2027-01-13T12:00:00Z"));
		mvc.perform(get("/api/v1/me/plans").cookie(again)).andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("account.archived"));

		mvc.perform(post("/api/v1/me/restore").with(csrf()).cookie(again)).andExpect(status().isNoContent());
		assertThat(archivedAt()).isNull();
		mvc.perform(get("/api/v1/me").cookie(again)).andExpect(jsonPath("$.deletesAt").doesNotExist());
		mvc.perform(get("/api/v1/me/plans").cookie(again)).andExpect(status().isOk());
		assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_entries a JOIN users u ON u.id = a.user_id "
				+ "WHERE a.action = 'account.restored' AND u.email = ?", Integer.class, email)).isEqualTo(1);
	}

	@Test
	void shouldAskGoogleOnlyAccountsToTypeTheWord() {
		long user = jdbc.queryForObject("INSERT INTO users (public_id, email, name, created_at, updated_at) VALUES "
				+ "(gen_random_uuid(), ?, 'Bia', now(), now()) RETURNING id", Long.class, "google-" + email);
		assertThatThrownBy(() -> accountData.delete(user, new DeleteAccountRequest(null, "excluir")))
				.isInstanceOf(BusinessException.class).hasMessage("account.delete.confirmation");
		accountData.delete(user, new DeleteAccountRequest(null, "EXCLUIR"));
		assertThat(jdbc.queryForObject("SELECT archived_at IS NOT NULL FROM users WHERE id = ?", Boolean.class, user)).isTrue();
	}

	private ResultActions delete(String content) throws Exception {
		return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/me")
				.with(csrf()).cookie(session).contentType(MediaType.APPLICATION_JSON).content(content));
	}

	private Object archivedAt() {
		return jdbc.queryForObject("SELECT archived_at FROM users WHERE email = ?", Object.class, email);
	}
}
