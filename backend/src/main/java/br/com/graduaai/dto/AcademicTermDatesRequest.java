package br.com.graduaai.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record AcademicTermDatesRequest(@NotNull LocalDate startsOn, @NotNull LocalDate endsOn) {
}
