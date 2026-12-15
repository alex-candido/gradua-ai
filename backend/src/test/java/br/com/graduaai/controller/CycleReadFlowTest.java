package br.com.graduaai.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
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
import org.springframework.test.web.servlet.ResultActions;

import br.com.graduaai.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;

// Sem calendário cadastrado valem as datas aproximadas: 2027.1 de 01/03 a 15/07 e 2027.2 de 01/08 a 15/12.
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, CycleReadFlowTest.Clocks.class })
class CycleReadFlowTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	MovableClock clock;

	Cookie session;
	UUID plan;

	@TestConfiguration
	static class Clocks {
		@Bean
		@Primary
		MovableClock movableClock() {
			return new MovableClock();
		}
	}

	static class MovableClock extends Clock {
		private Instant now = Instant.parse("2026-12-20T12:00:00Z");

		void set(String date) {
			now = LocalDate.parse(date).atTime(12, 0).toInstant(ZoneOffset.UTC);
		}

		@Override
		public ZoneId getZone() {
			return ZoneId.of("America/Fortaleza");
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}
	}

	@BeforeEach
	void account() throws Exception {
		clock.set("2026-12-20");
		jdbc.update("DELETE FROM academic_terms");
		session = mvc.perform(post("/api/v1/public/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Ana\",\"email\":\"aluno-%s@exemplo.com\",\"password\":\"senha-forte-1\",\"acceptedTerms\":true}"
						.formatted(UUID.randomUUID())))
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");
		plan = new Drafts(mvc).saved(session, "2024.1", "", "{}");
	}

	@Test
	void shouldStartBetweenTermsAtTheNextOneWithApproximateDates() throws Exception {
		read().andExpect(jsonPath("$.cycle.current.term").value("2027.1"))
				.andExpect(jsonPath("$.cycle.current.startsOn").value("2027-03-01"))
				.andExpect(jsonPath("$.cycle.current.approximate").value(true))
				.andExpect(jsonPath("$.cycle.pending").doesNotExist())
				.andExpect(jsonPath("$.plan.terms[0].label").value("2027.1"));
	}

	@Test
	void shouldAskForTheEnrollment14DaysBeforeTheStart() throws Exception {
		clock.set("2027-02-15");
		read().andExpect(jsonPath("$.cycle.pending").value("enroll"))
				.andExpect(jsonPath("$.cycle.pendingTerm").value("2027.1"));
	}

	@Test
	void shouldUseTheInstitutionCalendarWhenTheTermIsRegistered() throws Exception {
		jdbc.update("INSERT INTO academic_terms (institution_id, code, starts_on, ends_on, created_at, updated_at) "
				+ "SELECT id, '2027.1', '2027-03-20', '2027-07-30', now(), now() FROM institutions WHERE slug = 'ufc'");
		clock.set("2027-03-01");
		read().andExpect(jsonPath("$.cycle.current.startsOn").value("2027-03-20"))
				.andExpect(jsonPath("$.cycle.current.approximate").value(false))
				.andExpect(jsonPath("$.cycle.pending").doesNotExist());
	}

	@Test
	void shouldKeepPlanningTheCurrentTermUntilTheEnrollmentIsConfirmed() throws Exception {
		clock.set("2027-04-15");
		read().andExpect(jsonPath("$.plan.terms[0].label").value("2027.1"))
				.andExpect(jsonPath("$.cycle.pending").value("enroll"));
	}

	@Test
	void shouldPlanFromTheNextTermCountingTheOngoingAsDoneForPrerequisites() throws Exception {
		clock.set("2027-04-15");
		ongoing("2027.1", "CK0001");
		read().andExpect(jsonPath("$.plan.terms[0].label").value("2027.2"))
				.andExpect(jsonPath("$.plan.terms[*].components[*].code", not(hasItem("CK0001"))))
				.andExpect(jsonPath("$.plan.terms[0].components[*].code", hasItem("CK0002")))
				.andExpect(jsonPath("$.done").isEmpty())
				.andExpect(jsonPath("$.cycle.terms[0].status").value("in_progress"))
				.andExpect(jsonPath("$.cycle.terms[0].components[0].code").value("CK0001"))
				.andExpect(jsonPath("$.cycle.pending").doesNotExist());
	}

	@Test
	void shouldAskHowItWent14DaysBeforeTheEndAndAfterIt() throws Exception {
		ongoing("2027.1", "CK0001");
		clock.set("2027-07-02");
		read().andExpect(jsonPath("$.cycle.pending").value("results")).andExpect(jsonPath("$.cycle.pendingTerm").value("2027.1"));
		clock.set("2027-08-10");
		read().andExpect(jsonPath("$.cycle.current.term").value("2027.2"))
				.andExpect(jsonPath("$.cycle.pending").value("results")).andExpect(jsonPath("$.cycle.pendingTerm").value("2027.1"));
	}

	private void ongoing(String term, String code) {
		long enrollment = jdbc.queryForObject("SELECT enrollment_id FROM plans WHERE public_id = ?", Long.class, plan);
		long studentTerm = jdbc.queryForObject("INSERT INTO student_terms (enrollment_id, term, status, created_at, updated_at) "
				+ "VALUES (?, ?, 0, now(), now()) RETURNING id", Long.class, enrollment, term);
		jdbc.update("INSERT INTO attempts (student_term_id, component_id, source, created_at, updated_at) "
				+ "SELECT ?, id, 3, now(), now() FROM curricular_components WHERE code = ?", studentTerm, code);
	}

	private ResultActions read() throws Exception {
		return mvc.perform(get("/api/v1/me/plans/" + plan).cookie(session)).andExpect(status().isOk());
	}
}
