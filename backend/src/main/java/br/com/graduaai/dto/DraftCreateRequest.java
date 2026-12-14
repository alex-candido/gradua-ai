package br.com.graduaai.dto;

import jakarta.validation.constraints.NotBlank;

public record DraftCreateRequest(@NotBlank String course, String curriculum) {
}
