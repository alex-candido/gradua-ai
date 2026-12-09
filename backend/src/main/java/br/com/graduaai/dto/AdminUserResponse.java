package br.com.graduaai.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AdminUserResponse(UUID publicId, String name, String email, boolean enabled, boolean emailVerified, List<String> roles,
		Instant createdAt, Instant lastLoginAt) {
}
