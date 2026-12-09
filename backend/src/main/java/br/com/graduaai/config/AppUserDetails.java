package br.com.graduaai.config;

import java.util.Collection;
import java.util.Set;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AppUserDetails implements UserDetails, CredentialsContainer, AuthenticatedUser {
	private final Long userId;
	private final String email;
	private String passwordHash;
	private final boolean enabled;
	private final Set<GrantedAuthority> authorities;

	public AppUserDetails(Long userId, String email, String passwordHash, boolean enabled,
			Set<GrantedAuthority> authorities) {
		this.userId = userId;
		this.email = email;
		this.passwordHash = passwordHash;
		this.enabled = enabled;
		this.authorities = Set.copyOf(authorities);
	}

	@Override public Long getUserId() { return userId; }
	@Override public String getUsername() { return email; }
	@Override public String getPassword() { return passwordHash; }
	@Override public boolean isEnabled() { return enabled; }
	@Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

	@Override
	public void eraseCredentials() {
		passwordHash = null;
	}
}
