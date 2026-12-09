package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.model.Role;
import br.com.graduaai.model.User;
import br.com.graduaai.repository.AuditEntryRepository;
import br.com.graduaai.repository.RoleRepository;
import br.com.graduaai.repository.UserRepository;
import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AdminApiTest {
	private static final String PASSWORD = "senha-forte-1";

	@Autowired
	MockMvc mvc;
	@Autowired
	UserRepository users;
	@Autowired
	RoleRepository roles;
	@Autowired
	AuditEntryRepository auditEntries;
	@Autowired
	PasswordEncoder passwordEncoder;

	@Test
	void shouldKeepStudentsAndVisitorsOutOfAdmin() throws Exception {
		mvc.perform(get("/api/v1/admin/dashboard")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/v1/admin/dashboard").cookie(login(create(Role.STUDENT)))).andExpect(status().isForbidden());
	}

	@Test
	void shouldLetAdminsOperateButNotSeeTheAuditNorChangeRoles() throws Exception {
		var admin = login(create(Role.ADMIN));
		var student = create(Role.STUDENT);
		mvc.perform(get("/api/v1/admin/dashboard").cookie(admin)).andExpect(status().isOk())
				.andExpect(jsonPath("$.catalog.version").exists());
		mvc.perform(get("/api/v1/admin/users").param("q", student.getEmail()).cookie(admin))
				.andExpect(jsonPath("$.totalElements").value(1));
		mvc.perform(get("/api/v1/admin/catalog").cookie(admin)).andExpect(status().isOk());
		mvc.perform(get("/api/v1/admin/audit").cookie(admin)).andExpect(status().isForbidden());
		send(put("/api/v1/admin/users/{id}/roles", student.getPublicId()), admin, "{\"admin\":true}")
				.andExpect(status().isForbidden());
	}

	@Test
	void shouldGrantAdminWithAuditAndEndTheSessions() throws Exception {
		var superuser = login(create(Role.SUPERUSER));
		var student = create(Role.STUDENT);
		var studentSession = login(student);
		var before = auditEntries.count();

		send(put("/api/v1/admin/users/{id}/roles", student.getPublicId()), superuser, "{\"admin\":true}")
				.andExpect(jsonPath("$.roles[0]").value("ROLE_ADMIN"));
		assertThat(auditEntries.count()).isEqualTo(before + 1);
		mvc.perform(get("/api/v1/me").cookie(studentSession)).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/v1/admin/dashboard").cookie(login(student))).andExpect(status().isOk());
		mvc.perform(get("/api/v1/admin/audit").cookie(superuser)).andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].action").value("users.grant-admin"));
	}

	@Test
	void shouldNotLetTheSuperuserChangeItself() throws Exception {
		var user = create(Role.SUPERUSER);
		send(put("/api/v1/admin/users/{id}/roles", user.getPublicId()), login(user), "{\"admin\":false}")
				.andExpect(status().isForbidden());
	}

	@Test
	void shouldValidateAcademicTerms() throws Exception {
		var admin = login(create(Role.ADMIN));
		var code = "20" + (10 + (int) (Math.random() * 89)) + ".2";
		term(admin, "2027-1", "2027-03-01", "2027-07-01").andExpect(status().isBadRequest());
		term(admin, code, "2027-07-01", "2027-03-01").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("calendar.term.dates"));
		term(admin, code, "2027-03-01", "2027-07-01").andExpect(status().isCreated());
		term(admin, code, "2027-03-01", "2027-07-01").andExpect(status().isConflict());
		mvc.perform(get("/api/v1/admin/calendar").param("institution", "ufc").cookie(admin))
				.andExpect(jsonPath("$[?(@.code == '%s')]".formatted(code)).exists());
	}

	@Test
	void shouldImportThroughTheSameImporterAndShowTheVersion() throws Exception {
		var admin = login(create(Role.ADMIN));
		send(post("/api/v1/admin/imports"), admin, "{\"version\":\"test-2\"}")
				.andExpect(jsonPath("$.status").value("COMPLETED"));
		mvc.perform(get("/api/v1/admin/imports").cookie(admin)).andExpect(jsonPath("$[0].version").value("test-2"));
		mvc.perform(get("/api/v1/public/catalog")).andExpect(jsonPath("$.version").value("test-2"));
	}

	private ResultActions term(Cookie session, String code, String startsOn, String endsOn) throws Exception {
		return send(post("/api/v1/admin/calendar"), session,
				"{\"institution\":\"ufc\",\"code\":\"%s\",\"startsOn\":\"%s\",\"endsOn\":\"%s\"}"
						.formatted(code, startsOn, endsOn));
	}

	private ResultActions send(MockHttpServletRequestBuilder request, Cookie session, String json) throws Exception {
		return mvc.perform(request.cookie(session).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private User create(String role) {
		var user = new User("u-" + UUID.randomUUID() + "@exemplo.com", "Pessoa");
		user.setPasswordHash(passwordEncoder.encode(PASSWORD));
		user.grant(roles.findByName(role).orElseThrow());
		return users.save(user);
	}

	private Cookie login(User user) throws Exception {
		return mvc.perform(post("/api/v1/public/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(user.getEmail(), PASSWORD)))
				.andExpect(status().isOk()).andReturn().getResponse().getCookie("SESSION");
	}
}
