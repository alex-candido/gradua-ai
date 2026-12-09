package br.com.graduaai.model;

import java.time.Instant;
import java.time.LocalDate;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "academic_terms")
@Getter
public class AcademicTerm extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "institution_id", nullable = false, updatable = false)
	private Institution institution;

	@Column(nullable = false, updatable = false)
	private String code;

	@Column(name = "starts_on", nullable = false)
	private LocalDate startsOn;

	@Column(name = "ends_on", nullable = false)
	private LocalDate endsOn;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected AcademicTerm() {
	}

	public AcademicTerm(Institution institution, String code, LocalDate startsOn, LocalDate endsOn) {
		this.institution = institution;
		this.code = code;
		this.startsOn = startsOn;
		this.endsOn = endsOn;
	}

	public void reschedule(LocalDate startsOn, LocalDate endsOn) {
		this.startsOn = startsOn;
		this.endsOn = endsOn;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
		updatedAt = createdAt;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = Instant.now();
	}
}
