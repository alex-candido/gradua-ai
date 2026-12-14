package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.config.AppOidcUser;
import br.com.graduaai.service.ConsentService;
import br.com.graduaai.service.GoogleLoginService;
import br.com.graduaai.service.GoogleLoginService.GoogleProfile;

@SpringBootTest(properties = { "gradua.google.client-id=id-de-teste", "gradua.google.client-secret=segredo-de-teste" })
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ConsentFlowTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	GoogleLoginService google;

	@Test
	void shouldRejectARegisterWithoutAcceptingTheTerms() throws Exception {
		register(uniqueEmail(), "").andExpect(status().isBadRequest());
		register(uniqueEmail(), ",\"acceptedTerms\":false").andExpect(status().isBadRequest());
	}

	@Test
	void shouldRecordBothDocumentsWithVersionAndTheClientIpBehindTheProxy() throws Exception {
		var email = uniqueEmail();
		mvc.perform(post("/api/v1/public/auth/register").with(csrf()).header("X-Forwarded-For", "203.0.113.7")
				.contentType(MediaType.APPLICATION_JSON).content(body(email, ",\"acceptedTerms\":true")))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.consentRequired").value(false));

		var rows = consentsOf(email);
		assertThat(rows).extracting(r -> ((Number) r.get("document")).intValue()).containsExactlyInAnyOrder(1, 2);
		assertThat(rows).allSatisfy(r -> {
			assertThat(r.get("version")).isEqualTo(ConsentService.CURRENT_VERSION);
			assertThat(r.get("ip")).isEqualTo("203.0.113.7");
		});
	}

	@Test
	void shouldAskAGoogleAccountToAcceptOnceWithoutDuplicating() throws Exception {
		var email = "consent-" + UUID.randomUUID() + "@exemplo.com";
		var userId = google.loginOrRegister(new GoogleProfile("sub-" + email, email, true, "Ana"));
		var me = asGoogle(userId, email);

		mvc.perform(get("/api/v1/me").with(me)).andExpect(jsonPath("$.consentRequired").value(true));
		mvc.perform(post("/api/v1/me/consents").with(me).with(csrf())).andExpect(status().isOk())
				.andExpect(jsonPath("$.consentRequired").value(false));
		mvc.perform(post("/api/v1/me/consents").with(me).with(csrf())).andExpect(status().isOk());

		assertThat(consentsOf(email)).hasSize(2);
	}

	private List<java.util.Map<String, Object>> consentsOf(String email) {
		return jdbc.queryForList("""
				SELECT c.document, c.version, host(c.ip_address) AS ip FROM user_consents c
				JOIN users u ON u.id = c.user_id WHERE u.email = ?""", email);
	}

	private ResultActions register(String email, String extra) throws Exception {
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content(body(email, extra)));
	}

	private static String body(String email, String extra) {
		return "{\"name\":\"Ana\",\"email\":\"%s\",\"password\":\"senha-forte-1\"%s}".formatted(email, extra);
	}

	private static RequestPostProcessor asGoogle(Long userId, String email) {
		var token = OidcIdToken.withTokenValue("t").subject("sub-" + email).claim("email", email).build();
		return oidcLogin().oidcUser(new AppOidcUser(userId, Set.of(), token, null));
	}

	private static String uniqueEmail() {
		return "aluno-" + UUID.randomUUID() + "@exemplo.com";
	}
}
