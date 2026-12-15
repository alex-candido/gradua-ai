package br.com.graduaai.dto;

import java.time.Instant;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

public record ScenarioSummaryResponse(UUID id, String name, @Schema(nullable = true) String graduation, Instant createdAt) {
}
