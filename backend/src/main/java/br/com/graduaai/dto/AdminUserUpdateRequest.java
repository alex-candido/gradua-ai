package br.com.graduaai.dto;

import jakarta.validation.constraints.NotNull;

public record AdminUserUpdateRequest(@NotNull Boolean enabled) {
}
