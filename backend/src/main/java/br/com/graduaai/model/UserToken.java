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
@Table(name = "user_tokens")
@Getter
public class UserToken extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, updatable = false)
	private User user;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false, updatable = false)
	private TokenPurpose purpose;

	@Column(name = "token_hash", nullable = false, updatable = false, unique = true)
	private String tokenHash;

	@Column(name = "expires_at", nullable = false, updatable = false)
	private Instant expiresAt;

	@Column(name = "used_at")
	private Instant usedAt;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected UserToken() {
	}

	public UserToken(User user, TokenPurpose purpose, String tokenHash, Instant expiresAt) {
		this.user = user;
		this.purpose = purpose;
		this.tokenHash = tokenHash;
		this.expiresAt = expiresAt;
	}

	public boolean isUsable(Instant now) {
		return usedAt == null && now.isBefore(expiresAt);
	}

	public void use(Instant now) {
		usedAt = now;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}
}
