package br.com.graduaai.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.model.AdjustmentKind;
import br.com.graduaai.model.Plan;
import br.com.graduaai.model.PlanAdjustment;
import br.com.graduaai.model.PlanKind;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class PlanSchemaTest {
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	EnrollmentRepository enrollments;
	@Autowired
	CurricularComponentRepository components;
	@Autowired
	PlanRepository plans;
	@Autowired
	PlanAdjustmentRepository adjustments;

	long curriculum;
	long enrollment;
	long calculo;

	@BeforeEach
	void data() {
		long institution = id("INSERT INTO institutions (slug, acronym, name, category, organization, city, state) "
				+ "VALUES ('teste', 'TST', 'Instituição de teste', 0, 0, 'Fortaleza', 'CE') RETURNING id");
		long campus = id(("INSERT INTO campuses (institution_id, slug, name, city, state, country) "
				+ "VALUES (%d, 'pici', 'Pici', 'Fortaleza', 'CE', 'BR') RETURNING id").formatted(institution));
		long course = id(("INSERT INTO courses (campus_id, slug, name, degree, modality, shift) "
				+ "VALUES (%d, 'tst-computacao', 'Curso', 0, 0, 3) RETURNING id").formatted(campus));
		curriculum = id(("INSERT INTO curricula (course_id, code, total_min_hours, mandatory_hours, elective_min_hours, "
				+ "activity_hours, min_semesters, max_semesters, standard_semesters) "
				+ "VALUES (%d, '2024.1', 3200, 2800, 200, 200, 8, 14, 10) RETURNING id").formatted(course));
		calculo = id(("INSERT INTO curricular_components (institution_id, kind, code, name, workload_hours) "
				+ "VALUES (%d, 0, 'CB0001', 'Cálculo I', 96) RETURNING id").formatted(institution));
		long user = id("INSERT INTO users (public_id, email, name, created_at, updated_at) "
				+ "VALUES (gen_random_uuid(), 'ana@exemplo.com', 'Ana', now(), now()) RETURNING id");
		long student = id("INSERT INTO students (user_id, created_at, updated_at) VALUES (%d, now(), now()) RETURNING id"
				.formatted(user));
		enrollment = id(("INSERT INTO enrollments (public_id, student_id, curriculum_id, entry_term, status, created_at, "
				+ "updated_at) VALUES (gen_random_uuid(), %d, %d, '2024.1', 0, now(), now()) RETURNING id")
				.formatted(student, curriculum));
	}

	@Test
	void shouldKeepOneMainPlanPerEnrollment() {
		plan(0);
		plan(1);
		assertThatThrownBy(() -> plan(0)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectASourcePlanOnTheMainPlan() {
		long main = plan(0);
		assertThatThrownBy(() -> jdbc.update("INSERT INTO plans (public_id, enrollment_id, kind, name, source_plan_id, "
				+ "created_at, updated_at) VALUES (gen_random_uuid(), ?, 0, 'Outro', ?, now(), now())", enrollment, main))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldAcceptASourceAndTargetOnAScenario() {
		long main = plan(0);
		jdbc.update("INSERT INTO plans (public_id, enrollment_id, kind, name, source_plan_id, target_curriculum_id, "
				+ "created_at, updated_at) VALUES (gen_random_uuid(), ?, 1, 'E se', ?, ?, now(), now())",
				enrollment, main, curriculum);
		assertThat(count("plans")).isEqualTo(2);
	}

	@Test
	void shouldRejectAZeroHourLimit() {
		assertThatThrownBy(() -> jdbc.update("INSERT INTO plans (public_id, enrollment_id, kind, name, max_hours_per_term, "
				+ "created_at, updated_at) VALUES (gen_random_uuid(), ?, 0, 'Plano', 0, now(), now())", enrollment))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRequireATermToPinOrDefer() {
		long plan = plan(0);
		assertThatThrownBy(() -> adjustment(plan, 0, null)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectATermWhenDropping() {
		long plan = plan(0);
		assertThatThrownBy(() -> adjustment(plan, 2, "'2027.1'")).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldKeepOneAdjustmentPerComponent() {
		long plan = plan(0);
		adjustment(plan, 1, "'2027.2'");
		assertThatThrownBy(() -> adjustment(plan, 2, null)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldDeletePlansAndAdjustmentsWithTheEnrollment() {
		adjustment(plan(0), 2, null);
		jdbc.update("DELETE FROM enrollments WHERE id = ?", enrollment);
		assertThat(count("plans") + count("plan_adjustments")).isZero();
	}

	@Test
	void shouldGenerateThePublicIdOfANewPlan() {
		var plan = plans.saveAndFlush(Plan.main(enrollments.getReferenceById(enrollment)));
		var id = plan.getPublicId();
		assertThat(id).isNotNull();
		var drop = new PlanAdjustment(plan, components.getReferenceById(calculo), AdjustmentKind.DROP, "2027.1");
		adjustments.saveAndFlush(drop);

		assertThat(plans.findByPublicId(id)).get().extracting(Plan::getKind).isEqualTo(PlanKind.MAIN);
		assertThat(drop.getTerm()).isNull();
		assertThat(jdbc.queryForObject("SELECT kind FROM plan_adjustments", Integer.class)).isEqualTo(2);
	}

	private long plan(int kind) {
		return id(("INSERT INTO plans (public_id, enrollment_id, kind, name, created_at, updated_at) "
				+ "VALUES (gen_random_uuid(), %d, %d, 'Plano', now(), now()) RETURNING id").formatted(enrollment, kind));
	}

	private void adjustment(long plan, int kind, String term) {
		jdbc.update(("INSERT INTO plan_adjustments (plan_id, component_id, kind, term, created_at) "
				+ "VALUES (%d, %d, %d, %s, now())").formatted(plan, calculo, kind, term));
	}

	private int count(String table) {
		return jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
	}

	private long id(String sql) {
		return jdbc.queryForObject(sql, Long.class);
	}
}
