package br.com.graduaai.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.test.web.servlet.MockMvc;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.config.AppOidcUser;
import br.com.graduaai.service.GoogleLoginService;
import br.com.graduaai.service.GoogleLoginService.GoogleProfile;

@SpringBootTest(properties = { "gradua.google.client-id=id-de-teste", "gradua.google.client-secret=segredo-de-teste" })
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class GoogleLoginTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	GoogleLoginService google;

	@Test
	void shouldSayGoogleIsOn() throws Exception {
		mvc.perform(get("/api/v1/public/auth/providers")).andExpect(jsonPath("$.google").value(true));
	}

	@Test
	void shouldSendTheBrowserToGoogle() throws Exception {
		mvc.perform(get("/oauth2/authorization/google")).andExpect(status().is3xxRedirection())
				.andExpect(header().string("Location", Matchers.startsWith("https://accounts.google.com/")));
	}

	@Test
	void shouldOpenMeForAGoogleSession() throws Exception {
		var email = "google-me@exemplo.com";
		var userId = google.loginOrRegister(new GoogleProfile("sub-me", email, true, "Ana"));
		var token = OidcIdToken.withTokenValue("t").subject("sub-me").claim("email", email).build();
		mvc.perform(get("/api/v1/me").with(oidcLogin().oidcUser(new AppOidcUser(userId, Set.of(), token, null))))
				.andExpect(status().isOk()).andExpect(jsonPath("$.loginMethods[0]").value("GOOGLE"));
	}
}
