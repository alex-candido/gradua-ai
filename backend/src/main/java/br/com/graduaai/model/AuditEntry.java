package br.com.graduaai.model;

import java.time.Instant;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "audit_entries")
@Getter
public class AuditEntry extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", updatable = false)
	private User user;

	@Column(name = "user_email", nullable = false, updatable = false)
	private String userEmail;

	@Column(nullable = false, updatable = false)
	private String action;

	@Column(updatable = false)
	private String target;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(updatable = false)
	private Map<String, Object> details;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected AuditEntry() {
	}

	public AuditEntry(User user, String action, String target, Map<String, Object> details) {
		this.user = user;
		this.userEmail = user.getEmail();
		this.action = action;
		this.target = target;
		this.details = details;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}
}
