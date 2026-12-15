package br.com.graduaai.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
public record MeResponse(
		UUID id,
		String name,
		String email,
		boolean emailVerified,
		boolean hasPassword,
		List<String> loginMethods,
		List<String> roles,
		List<String> authorities,
		boolean consentRequired,
		Instant deletesAt) {
}
