package br.com.graduaai.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.config.GraduaProperties;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.TokenPurpose;
import br.com.graduaai.model.User;
import br.com.graduaai.model.UserToken;
import br.com.graduaai.repository.UserRepository;
import br.com.graduaai.repository.UserTokenRepository;
import br.com.graduaai.service.mail.Mail;
import br.com.graduaai.service.mail.MailSender;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountEmailService {
	private static final Duration CONFIRMATION_TTL = Duration.ofHours(24);
	private static final Duration RESET_TTL = Duration.ofHours(1);
	private static final SecureRandom RANDOM = new SecureRandom();

	private final UserRepository users;
	private final UserTokenRepository tokens;
	private final MailSender mailSender;
	private final PasswordEncoder passwordEncoder;
	private final FindByIndexNameSessionRepository<? extends Session> sessions;
	private final GraduaProperties properties;
	private final Clock clock;

	@Transactional
	public void sendConfirmation(Long userId) {
		var user = users.findById(userId).orElseThrow(() -> new NotFoundException("user.not-found"));
		if (user.isEmailVerified()) {
			return;
		}
		var token = issue(user, TokenPurpose.EMAIL_CONFIRMATION, CONFIRMATION_TTL);
		mailSender.send(new Mail(user.getEmail(), "Confirme seu e-mail no Gradua Aí", """
				Olá, %s!

				Para confirmar seu e-mail no Gradua Aí, abra o link abaixo (vale por 24 horas):
				%s

				Se não foi você que criou a conta, ignore este e-mail.
				""".formatted(user.getName(), link("confirm", token))));
	}

	@Transactional
	public void confirmEmail(String token) {
		var user = use(token, TokenPurpose.EMAIL_CONFIRMATION);
		if (!user.isEmailVerified()) {
			user.setEmailVerifiedAt(clock.instant());
		}
	}

	@Transactional
	public void sendPasswordReset(String email) {
		users.findByEmailIgnoreCase(email.trim()).filter(User::isEnabled).ifPresent(user -> {
			var token = issue(user, TokenPurpose.PASSWORD_RESET, RESET_TTL);
			mailSender.send(new Mail(user.getEmail(), "Crie uma nova senha no Gradua Aí", """
					Olá, %s!

					Para criar uma nova senha no Gradua Aí, abra o link abaixo (vale por 1 hora):
					%s

					Se não foi você que pediu, ignore este e-mail: sua senha continua a mesma.
					""".formatted(user.getName(), link("reset", token))));
		});
	}

	@Transactional
	public void resetPassword(String token, String newPassword) {
		var user = use(token, TokenPurpose.PASSWORD_RESET);
		user.setPasswordHash(passwordEncoder.encode(newPassword));
		if (!user.isEmailVerified()) {
			user.setEmailVerifiedAt(clock.instant());
		}
		sessions.findByPrincipalName(user.getEmail()).keySet().forEach(sessions::deleteById);
	}

	private String issue(User user, TokenPurpose purpose, Duration ttl) {
		var bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		var token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		tokens.save(new UserToken(user, purpose, hash(token), clock.instant().plus(ttl)));
		return token;
	}

	private User use(String token, TokenPurpose purpose) {
		var userToken = tokens.findByTokenHash(hash(token))
				.filter(t -> t.getPurpose() == purpose && t.isUsable(clock.instant()))
				.orElseThrow(() -> new BusinessException("token.invalid"));
		userToken.use(clock.instant());
		return userToken.getUser();
	}

	private String link(String auth, String token) {
		return properties.frontendUrl() + "/?auth=" + auth + "&token=" + token;
	}

	public static String hash(String token) {
		try {
			return HexFormat.of().formatHex(
					MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
