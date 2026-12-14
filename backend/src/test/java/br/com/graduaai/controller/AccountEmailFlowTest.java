package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.model.TokenPurpose;
import br.com.graduaai.model.UserToken;
import br.com.graduaai.repository.UserRepository;
import br.com.graduaai.repository.UserTokenRepository;
import br.com.graduaai.service.AccountEmailService;
import br.com.graduaai.service.mail.Mail;
import br.com.graduaai.service.mail.MailSender;
import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AccountEmailFlowTest {
	private static final Pattern TOKEN = Pattern.compile("token=([A-Za-z0-9_-]+)");

	@Autowired
	MockMvc mvc;
	@Autowired
	UserRepository users;
	@Autowired
	UserTokenRepository tokens;
	@MockitoBean
	MailSender mailSender;

	@Test
	void shouldConfirmTheEmailWithTheLinkOnlyOnce() throws Exception {
		var email = uniqueEmail();
		var session = register(email);
		var token = lastToken();

		send("/api/v1/public/auth/email/confirm", "{\"token\":\"%s\"}".formatted(token)).andExpect(status().isNoContent());
		mvc.perform(get("/api/v1/me").cookie(session)).andExpect(jsonPath("$.emailVerified").value(true));
		send("/api/v1/public/auth/email/confirm", "{\"token\":\"%s\"}".formatted(token))
				.andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("token.invalid"));
	}

	@Test
	void shouldAnswerForgotTheSameWayForUnknownEmails() throws Exception {
		forgot(uniqueEmail()).andExpect(status().isNoContent());
		verify(mailSender, never()).send(any());
	}

	@Test
	void shouldResetThePasswordAndEndOpenSessions() throws Exception {
		var email = uniqueEmail();
		var session = register(email);
		clearInvocations(mailSender);
		forgot(email).andExpect(status().isNoContent());
		var token = lastToken();

		reset(token, "senha-nova-1").andExpect(status().isNoContent());
		mvc.perform(get("/api/v1/me").cookie(session)).andExpect(status().isUnauthorized());
		send("/api/v1/public/auth/login", "{\"email\":\"%s\",\"password\":\"senha-nova-1\"}".formatted(email))
				.andExpect(status().isOk());
		reset(token, "senha-nova-2").andExpect(status().isUnprocessableContent());
	}

	@Test
	void shouldRejectAnExpiredToken() throws Exception {
		var email = uniqueEmail();
		register(email);
		var user = users.findByEmailIgnoreCase(email).orElseThrow();
		tokens.save(new UserToken(user, TokenPurpose.PASSWORD_RESET, AccountEmailService.hash("vencido"),
				Instant.now().minusSeconds(60)));
		reset("vencido", "senha-nova-1").andExpect(status().isUnprocessableContent());
	}

	private String lastToken() {
		var captor = ArgumentCaptor.forClass(Mail.class);
		verify(mailSender, org.mockito.Mockito.atLeastOnce()).send(captor.capture());
		var matcher = TOKEN.matcher(captor.getValue().text());
		assertThat(matcher.find()).isTrue();
		return matcher.group(1);
	}

	private Cookie register(String email) throws Exception {
		return send("/api/v1/public/auth/register",
				"{\"name\":\"Ana\",\"email\":\"%s\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}".formatted(email))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}

	private ResultActions forgot(String email) throws Exception {
		return send("/api/v1/public/auth/password/forgot", "{\"email\":\"%s\"}".formatted(email));
	}

	private ResultActions reset(String token, String password) throws Exception {
		return send("/api/v1/public/auth/password/reset",
				"{\"token\":\"%s\",\"newPassword\":\"%s\"}".formatted(token, password));
	}

	private ResultActions send(String url, String json) throws Exception {
		return mvc.perform(post(url).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private static String uniqueEmail() {
		return "aluno-" + UUID.randomUUID() + "@exemplo.com";
	}
}
