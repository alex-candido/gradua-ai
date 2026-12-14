package br.com.graduaai.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;

// Cada grupo presente substitui o que havia; grupo ausente fica como está.
public record DraftUpdateRequest(
		String course,
		String curriculum,
		@Pattern(regexp = "^\\d{4}\\.[12]$", message = "{validation.term.code}") String entry,
		@Valid HistoryRequest history,
		@Valid PlanPreferencesRequest preferences) {
}
