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
@Table(name = "user_identities")
@Getter
public class UserIdentity extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, updatable = false)
	private User user;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false, updatable = false)
	private IdentityProvider provider;

	@Column(name = "provider_user_id", nullable = false, updatable = false)
	private String providerUserId;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected UserIdentity() {
	}

	public UserIdentity(User user, IdentityProvider provider, String providerUserId) {
		this.user = user;
		this.provider = provider;
		this.providerUserId = providerUserId;
	}

	@PrePersist
	void onCreate() {
		createdAt = Instant.now();
	}
}
