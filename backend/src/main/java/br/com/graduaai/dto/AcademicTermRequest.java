package br.com.graduaai.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AcademicTermRequest(@NotBlank String institution,
		@NotBlank @Pattern(regexp = "\\d{4}\\.[1-4]", message = "{validation.term.code}") String code,
		@NotNull LocalDate startsOn, @NotNull LocalDate endsOn) {
}
