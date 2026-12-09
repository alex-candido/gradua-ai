package br.com.graduaai.config;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.service.AppUserDetailsService;
import br.com.graduaai.service.GoogleLoginService;
import br.com.graduaai.service.GoogleLoginService.GoogleProfile;
@Component
public class GoogleOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

	private final OidcUserService delegate = new OidcUserService();
	private final GoogleLoginService googleLoginService;
	private final AppUserDetailsService userDetailsService;

	public GoogleOidcUserService(GoogleLoginService googleLoginService, AppUserDetailsService userDetailsService) {
		this.googleLoginService = googleLoginService;
		this.userDetailsService = userDetailsService;
	}

	@Override
	public OidcUser loadUser(OidcUserRequest request) {
		var googleUser = delegate.loadUser(request);
		var profile = new GoogleProfile(googleUser.getSubject(), googleUser.getEmail(),
				Boolean.TRUE.equals(googleUser.getEmailVerified()), googleUser.getFullName());

		try {
			var userId = googleLoginService.loginOrRegister(profile);
			return new AppOidcUser(userId, userDetailsService.authoritiesFor(userId), googleUser.getIdToken(),
					googleUser.getUserInfo());
		}
		catch (BusinessException ex) {
			throw new OAuth2AuthenticationException(new OAuth2Error(ex.getCode()), ex.getCode());
		}
	}
}
