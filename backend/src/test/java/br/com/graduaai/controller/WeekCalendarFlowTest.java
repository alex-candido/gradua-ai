package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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

import br.com.graduaai.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;

// Exportar a semana para a agenda (.ics), B2.
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, CycleReadFlowTest.Clocks.class })
class WeekCalendarFlowTest {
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
		send("/terms/2027.1/enrollment", "{\"codes\":[\"CK0001\",\"CK0003\"]}");
	}

	@Test
	void shouldRepeatEachMeetingWeeklyUntilTheEndOfTheTerm() throws Exception {
		send("/week/CK0001", "{\"teacher\":\"Prof. Ana Lima\",\"meetings\":["
				+ "{\"weekday\":1,\"startsAt\":\"08:00\",\"endsAt\":\"10:00\",\"room\":\"Bloco 910, sala 3\"},"
				+ "{\"weekday\":3,\"startsAt\":\"08:00\",\"endsAt\":\"10:00\"}]}");
		var ics = mvc.perform(get("/api/v1/me/plans/" + plan + "/week.ics").cookie(session))
				.andExpect(status().isOk())
				.andExpect(header().string("Content-Type", org.hamcrest.Matchers.startsWith("text/calendar")))
				.andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("gradua-2027.1.ics")))
				.andReturn().getResponse().getContentAsString();
		assertThat(ics).startsWith("BEGIN:VCALENDAR\r\n").endsWith("END:VCALENDAR\r\n");
		assertThat(ics.split("BEGIN:VEVENT", -1)).hasSize(3);
		assertThat(ics).contains("DTSTART;TZID=America/Fortaleza:20270301T080000")
				.contains("DTEND;TZID=America/Fortaleza:20270301T100000")
				.contains("DTSTART;TZID=America/Fortaleza:20270303T080000")
				.contains("RRULE:FREQ=WEEKLY;UNTIL=20270716T025959Z")
				.contains("LOCATION:Bloco 910\\, sala 3")
				.contains("DESCRIPTION:CK0001 · Prof. Ana Lima");
	}

	@Test
	void shouldStartFromTodayWhenTheTermAlreadyBegan() throws Exception {
		send("/week/CK0001", "{\"meetings\":[{\"weekday\":1,\"startsAt\":\"08:00\",\"endsAt\":\"10:00\"}]}");
		clock.set("2027-04-07");
		var ics = mvc.perform(get("/api/v1/me/plans/" + plan + "/week.ics").cookie(session))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
		assertThat(ics).contains("DTSTART;TZID=America/Fortaleza:20270412T080000");
	}

	@Test
	void shouldAnswerNotFoundWithoutMeetings() throws Exception {
		mvc.perform(get("/api/v1/me/plans/" + plan + "/week.ics").cookie(session)).andExpect(status().isNotFound());
	}

	private void send(String path, String body) throws Exception {
		mvc.perform(put("/api/v1/me/plans/" + plan + path).with(csrf()).cookie(session)
				.contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
	}
}
