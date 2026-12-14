package br.com.graduaai.model;

import java.net.InetAddress;
import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
@Table(name = "user_consents")
@Getter
public class UserConsent extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, updatable = false)
	private User user;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false, updatable = false)
	private ConsentDocument document;

	@Column(nullable = false, updatable = false, length = 10)
	private String version;

	@JdbcTypeCode(SqlTypes.INET)
	@Column(name = "ip_address", updatable = false)
	private InetAddress ipAddress;

	@Column(name = "accepted_at", nullable = false, updatable = false)
	private Instant acceptedAt;

	protected UserConsent() {
	}

	public UserConsent(User user, ConsentDocument document, String version, InetAddress ipAddress) {
		this.user = user;
		this.document = document;
		this.version = version;
		this.ipAddress = ipAddress;
	}

	@PrePersist
	void onCreate() {
		acceptedAt = Instant.now();
	}
}
