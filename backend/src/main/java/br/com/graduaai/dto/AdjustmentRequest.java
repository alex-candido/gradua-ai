package br.com.graduaai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AdjustmentRequest(
		@NotBlank @Pattern(regexp = "pin|defer|drop") String kind,
		@Pattern(regexp = "^\\d{4}\\.[12]$", message = "{validation.term.code}") String term) {
}
