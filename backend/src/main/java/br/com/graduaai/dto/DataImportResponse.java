package br.com.graduaai.dto;

import java.time.Instant;

public record DataImportResponse(Long id, String version, Instant importedAt, String status, String message, int courses, int components) {
}
