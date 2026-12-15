package br.com.graduaai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

// Novo cenário; sem nome, vira "Cenário N".
public record ScenarioRequest(@Schema(nullable = true, example = "E se eu trancar 2027.1") @Size(max = 100) String name) {
}
