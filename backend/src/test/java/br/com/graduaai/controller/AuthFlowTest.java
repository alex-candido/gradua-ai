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

import org.junit.jupiter.api.Test;

import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.repository.StudentRepository;
import br.com.graduaai.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthFlowTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	UserRepository users;
	@Autowired
	StudentRepository students;

	@Test
	void shouldRegisterAsStudentAndBeLoggedIn() throws Exception {
		var email = uniqueEmail();
		var session = session(register(email, "senha-forte-1").andExpect(status().isCreated())
				.andExpect(jsonPath("$.roles[0]").value("ROLE_STUDENT"))
				.andExpect(jsonPath("$.emailVerified").value(false)));

		mvc.perform(get("/api/v1/me").cookie(session)).andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(email));
		var user = users.findByEmailIgnoreCase(email).orElseThrow();
		assertThat(students.findByUser(user)).isPresent();
	}

	@Test
	void shouldRejectAnEmailAlreadyUsedInAnyCase() throws Exception {
		var email = uniqueEmail();
		register(email, "senha-forte-1").andExpect(status().isCreated());
		register(email.toUpperCase(), "senha-forte-2").andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("account.email-taken"));
	}

	@Test
	void shouldRejectAShortPassword() throws Exception {
		register(uniqueEmail(), "123").andExpect(status().isBadRequest());
	}

	@Test
	void shouldAnswerTheSameForWrongPasswordAndUnknownEmail() throws Exception {
		var email = uniqueEmail();
		register(email, "senha-forte-1");
		login(email, "errada-123").andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("auth.bad-credentials"));
		login(uniqueEmail(), "errada-123").andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("auth.bad-credentials"));
	}

	@Test
	void shouldNotLetABlockedAccountIn() throws Exception {
		var email = uniqueEmail();
		register(email, "senha-forte-1");
		var user = users.findByEmailIgnoreCase(email).orElseThrow();
		user.setEnabled(false);
		users.save(user);
		login(email, "senha-forte-1").andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("auth.account-disabled"));
	}

	@Test
	void shouldSayGoogleIsOffWithoutItsVariables() throws Exception {
		mvc.perform(get("/api/v1/public/auth/providers")).andExpect(jsonPath("$.google").value(false));
	}

	@Test
	void shouldAskForLoginOnMe() throws Exception {
		mvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
	}

	@Test
	void shouldKeepTheCatalogOpen() throws Exception {
		mvc.perform(get("/api/v1/institutions")).andExpect(status().isOk());
	}

	@Test
	void shouldChangeNameAndPasswordThenLogOut() throws Exception {
		var email = uniqueEmail();
		var session = session(register(email, "senha-forte-1"));
		mvc.perform(patch("/api/v1/me").cookie(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Novo Nome\"}")).andExpect(jsonPath("$.name").value("Novo Nome"));
		mvc.perform(put("/api/v1/me/password").cookie(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"currentPassword\":\"errada-123\",\"newPassword\":\"senha-forte-2\"}"))
				.andExpect(status().isUnprocessableContent());
		mvc.perform(put("/api/v1/me/password").cookie(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"currentPassword\":\"senha-forte-1\",\"newPassword\":\"senha-forte-2\"}"))
				.andExpect(status().is2xxSuccessful());
		mvc.perform(post("/api/v1/auth/logout").cookie(session).with(csrf())).andExpect(status().isNoContent());
		mvc.perform(get("/api/v1/me").cookie(session)).andExpect(status().isUnauthorized());
		login(email, "senha-forte-2").andExpect(status().isOk());
	}

	@Test
	void shouldRequireCsrfOnLoggedInChanges() throws Exception {
		var session = session(register(uniqueEmail(), "senha-forte-1"));
		mvc.perform(patch("/api/v1/me").cookie(session).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"X\"}")).andExpect(status().isForbidden());
	}

	private ResultActions register(String email, String password) throws Exception {
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"%s\",\"password\":\"%s\",\"acceptedTerms\":true}".formatted(email, password)));
	}

	private ResultActions login(String email, String password) throws Exception {
		return mvc.perform(post("/api/v1/public/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)));
	}

	private static Cookie session(ResultActions result) {
		return result.andReturn().getResponse().getCookie("SESSION");
	}

	private static String uniqueEmail() {
		return "aluno-" + UUID.randomUUID() + "@exemplo.com";
	}
}
