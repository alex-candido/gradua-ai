package br.com.graduaai.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.TestcontainersConfiguration;

// O quadro de horários da instituição, para a prévia do código do SIGAA (B2).
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ClassSlotsApiTest {
	@Autowired
	MockMvc mvc;
	@Autowired
	JdbcTemplate jdbc;

	@Test
	void shouldBringTheSlotsOfTheInstitutionByShift() throws Exception {
		mvc.perform(get("/api/v1/institutions/ufc")).andExpect(status().isOk())
				.andExpect(jsonPath("$.classSlots.length()").value(15))
				.andExpect(jsonPath("$.classSlots[0].shift").value("M"))
				.andExpect(jsonPath("$.classSlots[0].slot").value(1))
				.andExpect(jsonPath("$.classSlots[0].startsAt").value("08:00"))
				.andExpect(jsonPath("$.classSlots[0].endsAt").value("09:00"))
				.andExpect(jsonPath("$.classSlots[5].shift").value("T"));
	}

	@Test
	void shouldBringAnEmptyListWithoutSlots() throws Exception {
		jdbc.update("DELETE FROM class_slots");
		mvc.perform(get("/api/v1/institutions/ufc")).andExpect(status().isOk())
				.andExpect(jsonPath("$.classSlots").isEmpty());
	}
}
