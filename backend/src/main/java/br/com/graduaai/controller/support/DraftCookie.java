package br.com.graduaai.controller.support;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import br.com.graduaai.config.GraduaProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

// O cookie que diz qual navegador criou o rascunho; no banco fica só o hash dele.
@Component
@RequiredArgsConstructor
public class DraftCookie {
	public static final String NAME = "gradua_draft";
	private static final Duration MAX_AGE = Duration.ofDays(60);

	private final GraduaProperties properties;
	private final SecureRandom random = new SecureRandom();

	public String hash(HttpServletRequest request) {
		var token = token(request);
		return token == null ? null : sha256(token);
	}

	public String hashOrIssue(HttpServletRequest request, HttpServletResponse response) {
		var token = token(request);
		if (token == null) {
			var bytes = new byte[32];
			random.nextBytes(bytes);
			token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
			var cookie = ResponseCookie.from(NAME, token).httpOnly(true).secure(properties.frontendUrl().startsWith("https"))
					.sameSite("Lax").path("/api").maxAge(MAX_AGE).build();
			response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
		}
		return sha256(token);
	}

	private static String token(HttpServletRequest request) {
		if (request.getCookies() == null) {
			return null;
		}
		return Arrays.stream(request.getCookies()).filter(c -> NAME.equals(c.getName())).map(Cookie::getValue)
				.filter(value -> value.matches("^[A-Za-z0-9_-]{43}$")).findFirst().orElse(null);
	}

	private static String sha256(String token) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
