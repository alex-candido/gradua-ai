package br.com.graduaai.model;

import java.time.Instant;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "plan_adjustments")
@Getter
public class PlanAdjustment extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "plan_id", nullable = false, updatable = false)
	private Plan plan;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "component_id", nullable = false, updatable = false)
	private CurricularComponent component;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private AdjustmentKind kind;

	private String term;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected PlanAdjustment() {
	}

	public PlanAdjustment(Plan plan, CurricularComponent component, AdjustmentKind kind, String term) {
		this.plan = plan;
		this.component = component;
		change(kind, term);
	}

	public void change(AdjustmentKind kind, String term) {
		this.kind = kind;
		this.term = kind == AdjustmentKind.DROP ? null : term;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}
}
