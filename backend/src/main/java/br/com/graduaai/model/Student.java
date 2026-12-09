package br.com.graduaai.model;

import java.time.Instant;

import br.com.graduaai.model.support.TimestampedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "students")
@Getter
public class Student extends TimestampedEntity {
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, updatable = false, unique = true)
	private User user;

	@Setter
	@Column(name = "aggregate_consent_at")
	private Instant aggregateConsentAt;

	protected Student() {
	}

	public Student(User user) {
		this.user = user;
	}
}
