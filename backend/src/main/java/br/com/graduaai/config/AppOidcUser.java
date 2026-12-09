package br.com.graduaai.config;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
public class AppOidcUser extends DefaultOidcUser implements AuthenticatedUser {

	private final Long userId;

	public AppOidcUser(Long userId, Collection<? extends GrantedAuthority> authorities, OidcIdToken idToken,
			OidcUserInfo userInfo) {
		super(authorities, idToken, userInfo, "email");
		this.userId = userId;
	}

	@Override
	public Long getUserId() {
		return userId;
	}
}
