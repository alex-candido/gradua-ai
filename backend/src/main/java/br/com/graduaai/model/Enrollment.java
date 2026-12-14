package br.com.graduaai.model;

import java.time.Instant;

import br.com.graduaai.model.support.PublicEntity;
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
@Table(name = "enrollments")
@Getter
public class Enrollment extends PublicEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "student_id", nullable = false, updatable = false)
	private Student student;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "curriculum_id", nullable = false)
	private Curriculum curriculum;

	@Column(name = "entry_term", nullable = false)
	private String entryTerm;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private EnrollmentStatus status = EnrollmentStatus.ACTIVE;

	@Column(name = "closed_at")
	private Instant closedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "previous_enrollment_id")
	private Enrollment previous;

	protected Enrollment() {
	}

	public Enrollment(Student student, Curriculum curriculum, String entryTerm) {
		this.student = student;
		this.curriculum = curriculum;
		this.entryTerm = entryTerm;
	}

	public void moveTo(Curriculum curriculum, String entryTerm) {
		this.curriculum = curriculum;
		this.entryTerm = entryTerm;
	}

	public void close(Instant now) {
		status = EnrollmentStatus.CLOSED;
		closedAt = now;
	}

	public boolean isActive() {
		return status == EnrollmentStatus.ACTIVE;
	}
}
