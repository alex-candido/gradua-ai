package br.com.graduaai.model;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import br.com.graduaai.model.support.PublicEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
public class User extends PublicEntity {
	@Column(nullable = false)
	private String email;

	@Setter
	@Column(name = "password_hash")
	private String passwordHash;

	@Setter
	@Column(nullable = false)
	private String name;

	@Setter
	@Column(nullable = false)
	private boolean enabled = true;

	@Setter
	@Column(name = "email_verified_at")
	private Instant emailVerifiedAt;

	@Setter
	@Column(name = "last_login_at")
	private Instant lastLoginAt;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "users_roles",
			joinColumns = @JoinColumn(name = "user_id"),
			inverseJoinColumns = @JoinColumn(name = "role_id"))
	private Set<Role> roles = new LinkedHashSet<>();

	protected User() {
	}

	public User(String email, String name) {
		this.email = email.trim().toLowerCase();
		this.name = name.trim();
	}

	public boolean hasPassword() {
		return passwordHash != null;
	}

	public boolean isEmailVerified() {
		return emailVerifiedAt != null;
	}

	public boolean hasRole(String role) {
		return roles.stream().anyMatch(r -> r.getName().equals(role));
	}

	public void grant(Role role) {
		roles.add(role);
	}

	public void revoke(Role role) {
		roles.remove(role);
	}

	public Set<Role> getRoles() { return Collections.unmodifiableSet(roles); }
}
