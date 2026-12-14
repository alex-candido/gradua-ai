package br.com.graduaai.model;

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
@Table(name = "attempts")
@Getter
public class Attempt extends TimestampedEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "student_term_id", nullable = false, updatable = false)
	private StudentTerm studentTerm;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "component_id", nullable = false, updatable = false)
	private CurricularComponent component;

	@Enumerated(EnumType.ORDINAL)
	private AttemptResult result;

	private Integer hours;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false, updatable = false)
	private AttemptSource source;

	protected Attempt() {
	}

	public Attempt(StudentTerm studentTerm, CurricularComponent component, AttemptResult result, Integer hours,
			AttemptSource source) {
		this.studentTerm = studentTerm;
		this.component = component;
		this.result = result;
		this.hours = hours;
		this.source = source;
	}
}
