package br.com.graduaai.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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

// Minha semana (B2): o semestre em curso com as aulas, ou o que fazer antes dele.
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, CycleReadFlowTest.Clocks.class })
class WeekReadFlowTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	CycleReadFlowTest.MovableClock clock;

	Cookie session;
	UUID plan;

	@BeforeEach
	void account() throws Exception {
		clock.set("2027-02-20");
		jdbc.update("DELETE FROM academic_terms");
		session = signup();
		plan = new Drafts(mvc).saved(session, "2024.1", "", "{}");
	}

	@Test
	void shouldAskForTheEnrollmentFirst() throws Exception {
		week().andExpect(jsonPath("$.mode").value("enroll"))
				.andExpect(jsonPath("$.term").value("2027.1"))
				.andExpect(jsonPath("$.courses").isEmpty());
	}

	@Test
	void shouldShowTheMeetingsOfTheTermInProgress() throws Exception {
		enroll("CK0001", "CK0003");
		meeting("CK0001", 1, "08:00", "10:00", "Bloco 910");
		meeting("CK0001", 3, "08:00", "10:00", null);
		jdbc.update("UPDATE attempts SET teacher = 'Prof. Ana Lima' WHERE component_id = "
				+ "(SELECT id FROM curricular_components WHERE code = 'CK0001')");
		week().andExpect(jsonPath("$.mode").value("week"))
				.andExpect(jsonPath("$.approximate").value(true))
				.andExpect(jsonPath("$.endsOn").value("2027-07-15"))
				.andExpect(jsonPath("$.courses.length()").value(2))
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0001')].teacher").value("Prof. Ana Lima"))
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0001')].meetings[0].weekday").value(1))
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0001')].meetings[0].startsAt").value("08:00"))
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0001')].meetings[0].room").value("Bloco 910"))
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0003')].meetings[*]").isEmpty())
				.andExpect(jsonPath("$.clashes").isEmpty());
	}

	@Test
	void shouldPointOutAClash() throws Exception {
		enroll("CK0001", "CK0003");
		meeting("CK0001", 1, "08:00", "10:00", null);
		meeting("CK0003", 1, "09:00", "11:00", null);
		meeting("CK0003", 2, "10:00", "12:00", null);
		week().andExpect(jsonPath("$.clashes.length()").value(1))
				.andExpect(jsonPath("$.clashes[0].weekday").value(1))
				.andExpect(jsonPath("$.clashes[0].startsAt").value("09:00"))
				.andExpect(jsonPath("$.clashes[0].endsAt").value("10:00"))
				.andExpect(jsonPath("$.clashes[0].codes.length()").value(2));
	}

	@Test
	void shouldPreviewTheNextTermWhenNoTermIsRunning() throws Exception {
		clock.set("2026-12-20");
		week().andExpect(jsonPath("$.mode").value("preview"))
				.andExpect(jsonPath("$.term").value("2027.1"))
				.andExpect(jsonPath("$.courses[0].meetings").isEmpty());
	}

	@Test
	void shouldPreviewTheNextTermAfterTheTermInProgressEnded() throws Exception {
		enroll("CK0001");
		clock.set("2027-07-20");
		week().andExpect(jsonPath("$.mode").value("preview"))
				.andExpect(jsonPath("$.term").value("2027.2"));
	}

	@Test
	void shouldHideAnotherStudentsWeek() throws Exception {
		mvc.perform(get("/api/v1/me/plans/" + plan + "/week").cookie(signup())).andExpect(status().isNotFound());
	}

	private ResultActions week() throws Exception {
		return mvc.perform(get("/api/v1/me/plans/" + plan + "/week").cookie(session)).andExpect(status().isOk());
	}

	private void enroll(String... codes) throws Exception {
		var body = "{\"codes\":[%s]}".formatted(String.join(",", java.util.Arrays.stream(codes).map(c -> "\"" + c + "\"").toList()));
		mvc.perform(put("/api/v1/me/plans/" + plan + "/terms/2027.1/enrollment").with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
	}

	private void meeting(String code, int weekday, String startsAt, String endsAt, String room) {
		jdbc.update("INSERT INTO class_meetings (attempt_id, weekday, starts_at, ends_at, room, created_at, updated_at) "
				+ "SELECT a.id, ?, ?::time, ?::time, ?, now(), now() FROM attempts a "
				+ "JOIN student_terms st ON st.id = a.student_term_id JOIN plans p ON p.enrollment_id = st.enrollment_id "
				+ "JOIN curricular_components c ON c.id = a.component_id WHERE p.public_id = ? AND c.code = ?",
				weekday, startsAt, endsAt, room, plan, code);
	}

	private Cookie signup() throws Exception {
		return mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
	}
}
