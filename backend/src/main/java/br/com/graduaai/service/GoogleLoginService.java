package br.com.graduaai.service;

import java.time.Clock;

import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.model.IdentityProvider;
import br.com.graduaai.model.User;
import br.com.graduaai.model.UserIdentity;
import br.com.graduaai.repository.UserIdentityRepository;
import br.com.graduaai.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GoogleLoginService {
	public record GoogleProfile(String subject, String email, boolean emailVerified, String name) {
	}

	private final UserRepository users;
	private final UserIdentityRepository identities;
	private final AuthService authService;
	private final FindByIndexNameSessionRepository<? extends Session> sessions;
	private final Clock clock;

	@Transactional
	public Long loginOrRegister(GoogleProfile profile) {
		if (!profile.emailVerified() || profile.email() == null) {
			throw new BusinessException("account.google.email-not-verified");
		}
		var linked = identities.findByProviderAndProviderUserId(IdentityProvider.GOOGLE, profile.subject());
		if (linked.isPresent()) {
			var user = ensureEnabled(linked.get().getUser());
			user.setLastLoginAt(clock.instant());
			return user.getId();
		}
		var existing = users.findByEmailIgnoreCase(AuthService.normalizeEmail(profile.email()));
		if (existing.isPresent()) {
			return link(ensureEnabled(existing.get()), profile).getId();
		}
		var name = profile.name() == null || profile.name().isBlank() ? profile.email() : profile.name();
		var user = authService.newStudent(profile.email(), name);
		user.setEmailVerifiedAt(clock.instant());
		identities.save(new UserIdentity(user, IdentityProvider.GOOGLE, profile.subject()));
		return user.getId();
	}

	private User link(User user, GoogleProfile profile) {
		if (identities.findByUser(user).stream().anyMatch(i -> i.getProvider() == IdentityProvider.GOOGLE)) {
			throw BusinessException.conflict("account.google.already-linked");
		}
		if (!user.isEmailVerified()) {
			// quem cadastrou o e-mail sem confirmar pode não ser o dono: a senha e as sessões dele caem
			user.setPasswordHash(null);
			user.setEmailVerifiedAt(clock.instant());
			sessions.findByPrincipalName(user.getEmail()).keySet().forEach(sessions::deleteById);
		}
		identities.save(new UserIdentity(user, IdentityProvider.GOOGLE, profile.subject()));
		return user;
	}

	private static User ensureEnabled(User user) {
		if (!user.isEnabled()) {
			throw new BusinessException("auth.account-disabled");
		}
		return user;
	}
}
