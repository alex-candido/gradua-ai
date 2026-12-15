package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import br.com.graduaai.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, DraftFlowTest.FixedClock.class })
class DraftFlowTest {
	@TestConfiguration(proxyBeanMethods = false)
	static class FixedClock {
		// Hoje = 20/12/2026: o plano começa em 2027.1 e o último semestre terminado é 2026.2.
		@Bean
		@Primary
		Clock fixedClock() {
			return Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneId.of("America/Fortaleza"));
		}
	}

	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;

	Drafts drafts;

	@BeforeEach
	void setUp() {
		drafts = new Drafts(mvc);
	}

	@Test
	void shouldCreateADraftWithAnIdFromTheApi() throws Exception {
		var created = drafts.create("2024.1").andExpect(status().isCreated())
				.andExpect(jsonPath("$.curriculum").value("2024.1"))
				.andExpect(jsonPath("$.entry").value("2027.1"))
				.andExpect(jsonPath("$.plan").exists());
		var cookie = created.andReturn().getResponse().getCookie("gradua_draft");
		assertThat(cookie).isNotNull();
		assertThat(cookie.isHttpOnly()).isTrue();
		assertThat(cookie.getPath()).isEqualTo("/api");

		var id = Drafts.id(created);
		var row = jdbc.queryForMap("SELECT e.status, e.student_id, e.draft_token_hash FROM enrollments e "
				+ "JOIN plans p ON p.enrollment_id = e.id WHERE p.public_id = ?", id);
		assertThat(row.get("status")).isEqualTo(3);
		assertThat(row.get("student_id")).isNull();
		assertThat(row.get("draft_token_hash")).isEqualTo(sha256(cookie.getValue()));
	}

	@Test
	void shouldKeepTheDraftToTheBrowserThatCreatedIt() throws Exception {
		var created = drafts.create("2024.1");
		var id = Drafts.id(created);
		var mine = created.andReturn().getResponse().getCookie("gradua_draft");
		var other = drafts.create("2024.1").andReturn().getResponse().getCookie("gradua_draft");

		mvc.perform(get("/api/v1/public/drafts/" + id).cookie(mine)).andExpect(status().isOk());
		mvc.perform(get("/api/v1/public/drafts/" + id)).andExpect(status().isNotFound());
		mvc.perform(get("/api/v1/public/drafts/" + id).cookie(other)).andExpect(status().isNotFound());
		drafts.patch(id, "{\"entry\":\"2024.1\"}", other).andExpect(status().isNotFound());
	}

	@Test
	void shouldWriteEachStepIntoTheSameDraft() throws Exception {
		var created = drafts.create("2024.1");
		var id = Drafts.id(created);
		var cookie = created.andReturn().getResponse().getCookie("gradua_draft");

		drafts.patch(id, "{\"entry\":\"2024.1\"}", cookie).andExpect(status().isOk());
		drafts.patch(id, "{\"history\":{\"done\":[\"CK0001\",\"CK0002\"],\"activityHours\":{\"CK0003\":40}}}", cookie)
				.andExpect(status().isOk());
		drafts.patch(id, "{\"preferences\":{\"maxHours\":256,\"maxCourses\":4}}", cookie).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id.toString()))
				.andExpect(jsonPath("$.entry").value("2024.1"))
				.andExpect(jsonPath("$.done.length()").value(2))
				.andExpect(jsonPath("$.activityHours.CK0003").value(40))
				.andExpect(jsonPath("$.maxHours").value(256))
				.andExpect(jsonPath("$.maxCourses").value(4));

		assertThat(history(id)).containsExactly("2024.1 CK0001 0", "2024.2 CK0002 0", "2026.2 CK0003 0 40");
		assertThat(jdbc.queryForObject("SELECT count(*) FROM plans WHERE public_id = ?", Integer.class, id)).isEqualTo(1);
	}

	@Test
	void shouldMoveTheHistoryWhenTheEntryChanges() throws Exception {
		var created = drafts.create("2024.1");
		var id = Drafts.id(created);
		var cookie = created.andReturn().getResponse().getCookie("gradua_draft");
		drafts.patch(id, Drafts.answers("2024.1", "\"CK0002\"", "{}"), cookie).andExpect(status().isOk());

		drafts.patch(id, "{\"entry\":\"2025.1\"}", cookie).andExpect(status().isOk());
		assertThat(history(id)).containsExactly("2025.2 CK0002 0");
	}

	@Test
	void shouldDropTheMarkedHistoryWhenTheCurriculumChanges() throws Exception {
		jdbc.update("INSERT INTO curricula (course_id, code, total_min_hours, mandatory_hours, elective_min_hours, "
				+ "activity_hours, min_semesters, max_semesters, standard_semesters) SELECT id, '1999.1', 1, 1, 0, 0, 1, 1, 1 "
				+ "FROM courses WHERE slug = ? ON CONFLICT DO NOTHING", Drafts.COURSE);
		var created = drafts.create("2024.1");
		var id = Drafts.id(created);
		var cookie = created.andReturn().getResponse().getCookie("gradua_draft");
		drafts.patch(id, Drafts.answers("2024.1", "\"CK0001\"", "{}"), cookie).andExpect(status().isOk());

		drafts.patch(id, "{\"course\":\"%s\",\"curriculum\":\"1999.1\"}".formatted(Drafts.COURSE), cookie)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.curriculum").value("1999.1"))
				.andExpect(jsonPath("$.done.length()").value(0));
		assertThat(history(id)).isEmpty();
	}

	@Test
	void shouldRejectWrongAnswers() throws Exception {
		var created = drafts.create("2024.1");
		var id = Drafts.id(created);
		var cookie = created.andReturn().getResponse().getCookie("gradua_draft");
		drafts.patch(id, "{\"entry\":\"2027.2\"}", cookie).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.entry.future"));
		drafts.patch(id, "{\"history\":{\"done\":[\"XX9999\"]}}", cookie).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.component.unknown"));
		drafts.patch(id, "{\"preferences\":{\"track\":\"nenhuma\"}}", cookie).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.track.unknown"));
	}

	@Test
	void shouldLimitTheDraftsOfABrowserPerHour() throws Exception {
		var cookie = drafts.create("2024.1").andReturn().getResponse().getCookie("gradua_draft");
		for (int i = 1; i < 20; i++) {
			drafts.create("2024.1", cookie).andExpect(status().isCreated());
		}
		drafts.create("2024.1", cookie).andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.code").value("draft.too-many"));
	}

	@Test
	void shouldSaveTheSameDraftIntoTheAccount() throws Exception {
		var created = drafts.create("2024.1");
		var id = Drafts.id(created);
		var cookie = created.andReturn().getResponse().getCookie("gradua_draft");
		drafts.patch(id, Drafts.answers("2024.1", "\"CK0001\"", "{}"), cookie).andExpect(status().isOk());
		var session = signup();

		drafts.save(id, false, session, cookie).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id.toString()))
				.andExpect(jsonPath("$.created").value(true));
		var row = jdbc.queryForMap("SELECT e.status, e.student_id, e.draft_token_hash FROM enrollments e "
				+ "JOIN plans p ON p.enrollment_id = e.id WHERE p.public_id = ?", id);
		assertThat(row.get("status")).isEqualTo(0);
		assertThat(row.get("student_id")).isNotNull();
		assertThat(row.get("draft_token_hash")).isNull();
		assertThat(history(id)).containsExactly("2024.1 CK0001 0");
		mvc.perform(get("/api/v1/me/plans/" + id).cookie(session)).andExpect(status().isOk());

		drafts.save(id, false, session).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id.toString()))
				.andExpect(jsonPath("$.created").value(false));
	}

	@Test
	void shouldGiveTheDraftToTheStudentWhenCreatedLoggedIn() throws Exception {
		var session = signup();
		var created = drafts.create("2024.1", session).andExpect(status().isCreated());
		var id = Drafts.id(created);
		assertThat(created.andReturn().getResponse().getCookie("gradua_draft")).isNull();
		assertThat(jdbc.queryForObject("SELECT e.student_id IS NOT NULL AND e.draft_token_hash IS NULL FROM enrollments e "
				+ "JOIN plans p ON p.enrollment_id = e.id WHERE p.public_id = ?", Boolean.class, id)).isTrue();

		mvc.perform(get("/api/v1/public/drafts/" + id).cookie(signup())).andExpect(status().isNotFound());
		mvc.perform(get("/api/v1/public/drafts/" + id).cookie(session)).andExpect(status().isOk());
	}

	@Test
	void shouldNotSaveSomeoneElsesDraft() throws Exception {
		var id = Drafts.id(drafts.create("2024.1"));
		drafts.save(id, false, signup()).andExpect(status().isNotFound());
		drafts.save(UUID.randomUUID(), false, signup()).andExpect(status().isNotFound());
	}

	@Test
	void shouldRequireLoginToSave() throws Exception {
		var created = drafts.create("2024.1");
		drafts.save(Drafts.id(created), false, created.andReturn().getResponse().getCookie("gradua_draft"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void shouldAskBeforeReplacingACourseAlreadyPlanned() throws Exception {
		var session = signup();
		var first = drafts.saved(session, "2024.1", "\"CK0001\"", "{}");
		var second = Drafts.id(drafts.create("2024.1", session));
		drafts.patch(second, "{\"entry\":\"2025.1\"}", session).andExpect(status().isOk());

		drafts.save(second, false, session).andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("plan.curriculum-exists"));
		drafts.save(second, true, session).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(second.toString()));

		assertThat(enrollmentStatus(first)).isEqualTo(2);
		assertThat(enrollmentStatus(second)).isEqualTo(0);
	}

	@Test
	void shouldLimitTheActiveCoursesButNotTheDrafts() throws Exception {
		var session = signup();
		long student = jdbc.queryForObject("SELECT s.id FROM students s JOIN users u ON u.id = s.user_id "
				+ "WHERE u.email = ?", Long.class, lastEmail);
		for (int i = 0; i < 3; i++) {
			long curriculum = jdbc.queryForObject("INSERT INTO curricula (course_id, code, total_min_hours, mandatory_hours, "
					+ "elective_min_hours, activity_hours, min_semesters, max_semesters, standard_semesters) "
					+ "SELECT id, '18" + (10 + i) + ".1', 1, 1, 0, 0, 1, 1, 1 FROM courses "
					+ "WHERE slug = ? RETURNING id", Long.class, Drafts.COURSE);
			jdbc.update("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, status, created_at, "
					+ "updated_at) VALUES (gen_random_uuid(), ?, ?, '2024.1', 0, now(), now())", student, curriculum);
		}
		var id = Drafts.id(drafts.create("2024.1", session).andExpect(status().isCreated()));
		mvc.perform(get("/api/v1/me/plans").cookie(session)).andExpect(jsonPath("$[*].id", not(hasItem(id.toString()))));

		drafts.save(id, false, session).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("plan.limit"));
	}

	private String lastEmail;

	private Cookie signup() throws Exception {
		lastEmail = "aluno-" + UUID.randomUUID() + "@exemplo.com";
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"%s\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(lastEmail)))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}

	private int enrollmentStatus(UUID plan) {
		return jdbc.queryForObject("SELECT e.status FROM enrollments e JOIN plans p ON p.enrollment_id = e.id "
				+ "WHERE p.public_id = ?", Integer.class, plan);
	}

	private List<String> history(UUID plan) {
		return jdbc.queryForList("SELECT st.term || ' ' || c.code || ' ' || a.result || coalesce(' ' || a.hours, '') "
				+ "FROM attempts a JOIN student_terms st ON st.id = a.student_term_id "
				+ "JOIN plans p ON p.enrollment_id = st.enrollment_id "
				+ "JOIN curricular_components c ON c.id = a.component_id "
				+ "WHERE p.public_id = ? ORDER BY st.term, c.code", String.class, plan);
	}

	private static String sha256(String value) throws Exception {
		return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
	}
}
