package br.com.graduaai.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CurriculumLimitsTest {
	@Test
	void limitsFallBackWhenTermHoursAreMissing() {
		var curriculum = new Curriculum(null, "2024.1",
				new Curriculum.HourLimits(3600, 2400, 512, 688, null, null), 8, 15, 10);
		curriculum.include(new Discipline("A1", "A", 64), Nature.MANDATORY, 1);
		curriculum.include(new Discipline("A2", "B", 64), Nature.MANDATORY, 1);
		curriculum.include(new Discipline("B1", "C", 96), Nature.MANDATORY, 2);
		curriculum.include(new Discipline("B2", "D", 96), Nature.MANDATORY, 2);
		curriculum.include(new Discipline("O1", "E", 64), Nature.ELECTIVE, null);

		assertEquals(0, curriculum.getLimits().minHoursPerTerm());
		assertEquals(192, curriculum.getLimits().maxHoursPerTerm());
	}

	@Test
	void limitsKeepDeclaredTermHours() {
		var curriculum = new Curriculum(null, "2024.1",
				new Curriculum.HourLimits(3600, 2400, 512, 688, 128, 448), 8, 15, 10);

		assertEquals(128, curriculum.getLimits().minHoursPerTerm());
		assertEquals(448, curriculum.getLimits().maxHoursPerTerm());
	}
}
