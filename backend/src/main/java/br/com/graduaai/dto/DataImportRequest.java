package br.com.graduaai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DataImportRequest(@NotBlank @Size(max = 80) @Pattern(regexp = "[A-Za-z0-9._-]+") String version) {
}
