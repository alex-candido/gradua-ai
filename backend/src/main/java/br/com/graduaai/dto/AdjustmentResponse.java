package br.com.graduaai.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// expired = o semestre já passou: o ajuste fica guardado, mas não entra no cálculo.
public record AdjustmentResponse(String code, String kind, @Schema(nullable = true) String term, boolean expired) {
}
