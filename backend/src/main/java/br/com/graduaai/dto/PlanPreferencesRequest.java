package br.com.graduaai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Troca as três preferências juntas: vazio = sem trilha, o máximo da estrutura, sem limite de cadeiras.
// Com `name` (só em cenário), a rota só renomeia e as preferências ficam como estão.
public record PlanPreferencesRequest(String track, @Positive Integer maxHours, @Positive Integer maxCourses,
		@Schema(nullable = true) @Size(max = 100) String name) {
}
