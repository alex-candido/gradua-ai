package br.com.graduaai.dto;

import java.time.LocalDate;

public record AcademicTermResponse(Long id, String institution, String code, LocalDate startsOn, LocalDate endsOn) {
}
