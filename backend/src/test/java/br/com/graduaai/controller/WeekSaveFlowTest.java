package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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

// Salvar os horários das cadeiras do semestre em curso (B2).
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, CycleReadFlowTest.Clocks.class })
class WeekSaveFlowTest {
	private static final String MON_WED = "{\"teacher\":\"Prof. Ana Lima\",\"meetings\":["
			+ "{\"weekday\":1,\"startsAt\":\"08:00\",\"endsAt\":\"10:00\",\"room\":\"Bloco 910\"},"
			+ "{\"weekday\":3,\"startsAt\":\"08:00\",\"endsAt\":\"10:00\"}]}";

	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	CycleReadFlowTest.MovableClock clock;

	Cookie session;
	UUID plan;

	@BeforeEach
	void enrolled() throws Exception {
		clock.set("2027-02-20");
		jdbc.update("DELETE FROM academic_terms");
		session = mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
		plan = new Drafts(mvc).saved(session, "2024.1", "", "{}");
		send("/terms/2027.1/enrollment", "{\"codes\":[\"CK0001\",\"CK0003\"]}").andExpect(status().isOk());
	}

	@Test
	void shouldSaveTheMeetingsAndTheTeacherOfACourse() throws Exception {
		send("/week/CK0001", MON_WED).andExpect(status().isOk())
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0001')].teacher").value("Prof. Ana Lima"))
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0001')].meetings.length()").value(2))
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0001')].meetings[0].room").value("Bloco 910"));
	}

	@Test
	void shouldReplaceTheMeetingsOfACourse() throws Exception {
		send("/week/CK0001", MON_WED).andExpect(status().isOk());
		send("/week/CK0001", "{\"meetings\":[{\"weekday\":5,\"startsAt\":\"14:00\",\"endsAt\":\"16:00\"}]}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0001')].meetings.length()").value(1))
				.andExpect(jsonPath("$.courses[?(@.code == 'CK0001')].meetings[0].weekday").value(5));
		assertThat(jdbc.queryForObject("SELECT count(*) FROM attempts a JOIN student_terms st ON st.id = a.student_term_id "
				+ "JOIN plans p ON p.enrollment_id = st.enrollment_id WHERE p.public_id = ? AND a.teacher IS NOT NULL",
				Integer.class, plan)).isZero();
	}

	@Test
	void shouldSaveManyAtOnceSkippingCoursesOutsideTheTerm() throws Exception {
		send("/week", "{\"courses\":[{\"code\":\"CK0001\",\"meetings\":[{\"weekday\":1,\"startsAt\":\"08:00\",\"endsAt\":\"10:00\"}]},"
				+ "{\"code\":\"CK0003\",\"meetings\":[{\"weekday\":2,\"startsAt\":\"10:00\",\"endsAt\":\"12:00\"}]},"
				+ "{\"code\":\"CK0002\",\"meetings\":[{\"weekday\":4,\"startsAt\":\"10:00\",\"endsAt\":\"12:00\"}]}]}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.courses.length()").value(2));
		assertThat(meetings()).isEqualTo(2);
	}

	@Test
	void shouldRejectACourseOutsideTheTerm() throws Exception {
		send("/week/CK0002", MON_WED).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("week.course.unknown"));
	}

	@Test
	void shouldRejectAWeekdayOutsideMondayToSaturday() throws Exception {
		send("/week/CK0001", "{\"meetings\":[{\"weekday\":7,\"startsAt\":\"08:00\",\"endsAt\":\"10:00\"}]}")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("week.meeting.invalid"));
	}

	@Test
	void shouldRejectAMeetingThatEndsBeforeItStarts() throws Exception {
		send("/week/CK0001", "{\"meetings\":[{\"weekday\":1,\"startsAt\":\"10:00\",\"endsAt\":\"08:00\"}]}")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("week.meeting.invalid"));
	}

	@Test
	void shouldRejectMoreThanTwelveMeetings() throws Exception {
		var many = String.join(",", java.util.Collections.nCopies(13, "{\"weekday\":1,\"startsAt\":\"08:00\",\"endsAt\":\"09:00\"}"));
		send("/week/CK0001", "{\"meetings\":[" + many + "]}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("week.meeting.too-many"));
	}

	@Test
	void shouldRejectWhenNoTermIsRunning() throws Exception {
		clock.set("2027-07-20");
		send("/week/CK0001", MON_WED).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("week.not-running"));
	}

	@Test
	void shouldKeepTheMeetingsOfTheCoursesThatStayWhenCorrectingTheEnrollment() throws Exception {
		send("/week/CK0001", MON_WED).andExpect(status().isOk());
		send("/week/CK0003", "{\"meetings\":[{\"weekday\":2,\"startsAt\":\"10:00\",\"endsAt\":\"12:00\"}]}").andExpect(status().isOk());
		send("/terms/2027.1/enrollment", "{\"codes\":[\"CK0001\",\"CK0004\"]}").andExpect(status().isOk());
		assertThat(meetings()).isEqualTo(2);
		assertThat(jdbc.queryForObject("SELECT a.teacher FROM attempts a JOIN student_terms st ON st.id = a.student_term_id "
				+ "JOIN plans p ON p.enrollment_id = st.enrollment_id WHERE p.public_id = ? AND a.teacher IS NOT NULL",
				String.class, plan)).isEqualTo("Prof. Ana Lima");
	}

	@Test
	void shouldHideAnotherStudentsPlan() throws Exception {
		var other = mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Bia\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andReturn().getResponse().getCookie("SESSION");
		mvc.perform(put("/api/v1/me/plans/" + plan + "/week/CK0001").with(csrf()).cookie(other)
				.contentType(MediaType.APPLICATION_JSON).content(MON_WED)).andExpect(status().isNotFound());
	}

	private int meetings() {
		return jdbc.queryForObject("SELECT count(*) FROM class_meetings m JOIN attempts a ON a.id = m.attempt_id "
				+ "JOIN student_terms st ON st.id = a.student_term_id JOIN plans p ON p.enrollment_id = st.enrollment_id "
				+ "WHERE p.public_id = ?", Integer.class, plan);
	}

	private ResultActions send(String path, String body) throws Exception {
		return mvc.perform(put("/api/v1/me/plans/" + plan + path).with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(body));
	}
}
