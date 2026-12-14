package br.com.graduaai.model;

import java.time.Instant;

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
@Table(name = "student_terms")
@Getter
public class StudentTerm extends TimestampedEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "enrollment_id", nullable = false, updatable = false)
	private Enrollment enrollment;

	@Column(nullable = false, updatable = false)
	private String term;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private StudentTermStatus status;

	@Column(name = "closed_at")
	private Instant closedAt;

	protected StudentTerm() {
	}

	public StudentTerm(Enrollment enrollment, String term, StudentTermStatus status, Instant closedAt) {
		this.enrollment = enrollment;
		this.term = term;
		this.status = status;
		this.closedAt = closedAt;
	}
}
