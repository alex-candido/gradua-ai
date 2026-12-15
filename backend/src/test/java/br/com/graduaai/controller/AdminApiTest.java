package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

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
	@Autowired
	JdbcTemplate jdbc;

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

	@Test
	void shouldPurgeOnlyDraftsIdleForMoreThanThirtyDays() throws Exception {
		var admin = login(create(Role.ADMIN));
		long before = pending(admin);
		var old = draft(31);
		var recent = draft(29);
		assertThat(pending(admin)).isEqualTo(before + 1);

		send(post("/api/v1/admin/tasks/purge-drafts"), admin, "{}").andExpect(status().isOk())
				.andExpect(jsonPath("$.key").value("purge-drafts"))
				.andExpect(jsonPath("$.affected").value(before + 1));

		assertThat(jdbc.queryForObject("SELECT count(*) FROM plans WHERE public_id IN (?, ?)", Integer.class, old, recent))
				.isEqualTo(1);
		assertThat(jdbc.queryForObject("SELECT count(*) FROM plans WHERE public_id = ?", Integer.class, recent)).isEqualTo(1);
		assertThat(pending(admin)).isZero();
		var entry = jdbc.queryForMap("SELECT action, details ->> 'deleted' AS deleted FROM audit_entries ORDER BY id DESC LIMIT 1");
		assertThat(entry.get("action")).isEqualTo("tasks.purge-drafts");
		assertThat(entry.get("deleted")).isEqualTo(String.valueOf(before + 1));
	}

	@Test
	void shouldPurgeOnlyAccountsArchivedForMoreThan30Days() throws Exception {
		var admin = login(create(Role.ADMIN));
		long before = pending(admin, "purge-accounts");
		var old = create(Role.STUDENT);
		var recent = create(Role.STUDENT);
		jdbc.update("UPDATE users SET archived_at = now() - interval '31 days' WHERE id = ?", old.getId());
		jdbc.update("UPDATE users SET archived_at = now() - interval '29 days' WHERE id = ?", recent.getId());
		jdbc.update("INSERT INTO students (user_id, created_at, updated_at) VALUES (?, now(), now())", old.getId());
		assertThat(pending(admin, "purge-accounts")).isEqualTo(before + 1);

		send(post("/api/v1/admin/tasks/purge-accounts"), admin, "{}").andExpect(status().isOk())
				.andExpect(jsonPath("$.key").value("purge-accounts"))
				.andExpect(jsonPath("$.affected").value(before + 1));

		assertThat(jdbc.queryForObject("SELECT count(*) FROM users WHERE id = ?", Integer.class, old.getId())).isZero();
		assertThat(jdbc.queryForObject("SELECT count(*) FROM students WHERE user_id = ?", Integer.class, old.getId())).isZero();
		assertThat(jdbc.queryForObject("SELECT count(*) FROM users WHERE id = ?", Integer.class, recent.getId())).isEqualTo(1);
		var entry = jdbc.queryForMap("SELECT action, details ->> 'deleted' AS deleted FROM audit_entries ORDER BY id DESC LIMIT 1");
		assertThat(entry.get("action")).isEqualTo("tasks.purge-accounts");
	}

	@Test
	void shouldKeepStudentsAwayFromTheTasks() throws Exception {
		var student = login(create(Role.STUDENT));
		mvc.perform(get("/api/v1/admin/tasks").cookie(student)).andExpect(status().isForbidden());
		send(post("/api/v1/admin/tasks/purge-drafts"), student, "{}").andExpect(status().isForbidden());
		send(post("/api/v1/admin/tasks/purge-accounts"), student, "{}").andExpect(status().isForbidden());
	}

	private long pending(Cookie admin) throws Exception {
		return pending(admin, "purge-drafts");
	}

	private long pending(Cookie admin, String key) throws Exception {
		var body = mvc.perform(get("/api/v1/admin/tasks").cookie(admin)).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		List<Number> pending = JsonPath.read(body, "$[?(@.key == '" + key + "')].pending");
		return pending.getFirst().longValue();
	}

	// Rascunho sem dono, com um semestre feito, parado há tantos dias.
	private UUID draft(int idleDays) {
		long enrollment = jdbc.queryForObject("INSERT INTO enrollments (public_id, curriculum_id, entry_term, status, "
				+ "draft_token_hash, created_at, updated_at) SELECT gen_random_uuid(), id, '2024.1', 3, repeat('a', 64), "
				+ "now() - make_interval(days => ?), now() - make_interval(days => ?) FROM curricula LIMIT 1 RETURNING id",
				Long.class, idleDays, idleDays);
		jdbc.update("INSERT INTO student_terms (enrollment_id, term, status, created_at, updated_at) "
				+ "VALUES (?, '2024.1', 1, now(), now())", enrollment);
		var id = UUID.randomUUID();
		jdbc.update("INSERT INTO plans (public_id, enrollment_id, kind, name, created_at, updated_at) "
				+ "VALUES (?, ?, 0, 'Plano principal', now(), now())", id, enrollment);
		return id;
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
