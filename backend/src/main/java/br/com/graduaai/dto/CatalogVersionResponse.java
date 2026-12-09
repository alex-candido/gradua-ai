package br.com.graduaai.dto;

import java.time.Instant;

public record CatalogVersionResponse(String version, Instant importedAt, int courses, int components) {
}
