package br.com.graduaai.model;

import java.util.UUID;

import br.com.graduaai.model.support.TimestampedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "plans")
@Getter
public class Plan extends TimestampedEntity {
	public static final String MAIN_NAME = "Plano principal";

	// Vem do id da criação no /app/start, por isso não é gerado aqui.
	@Column(name = "public_id", nullable = false, updatable = false, unique = true)
	private UUID publicId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "enrollment_id", nullable = false, updatable = false)
	private Enrollment enrollment;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false, updatable = false)
	private PlanKind kind;

	@Column(nullable = false)
	private String name;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "source_plan_id", updatable = false)
	private Plan source;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "target_curriculum_id", updatable = false)
	private Curriculum targetCurriculum;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "track_id")
	private Track track;

	@Column(name = "max_hours_per_term")
	private Integer maxHoursPerTerm;

	@Column(name = "max_components_per_term")
	private Short maxComponentsPerTerm;

	@Column(name = "graduation_goal")
	private String graduationGoal;

	protected Plan() {
	}

	public static Plan main(UUID publicId, Enrollment enrollment) {
		var plan = new Plan();
		plan.publicId = publicId;
		plan.enrollment = enrollment;
		plan.kind = PlanKind.MAIN;
		plan.name = MAIN_NAME;
		return plan;
	}

	public void choose(Track track, Integer maxHoursPerTerm, Short maxComponentsPerTerm) {
		this.track = track;
		this.maxHoursPerTerm = maxHoursPerTerm;
		this.maxComponentsPerTerm = maxComponentsPerTerm;
	}
}
