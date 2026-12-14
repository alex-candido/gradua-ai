package br.com.graduaai.dto;

import jakarta.validation.constraints.Positive;

// Troca as três preferências juntas: vazio = sem trilha, o máximo da estrutura, sem limite de cadeiras.
public record PlanPreferencesRequest(String track, @Positive Integer maxHours, @Positive Integer maxCourses) {
}
