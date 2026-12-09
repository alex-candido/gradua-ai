package br.com.graduaai.dto;

import java.time.Instant;
import java.util.Map;

public record AuditEntryResponse(Long id, String userEmail, String action, String target, Map<String, Object> details, Instant createdAt) {
}
