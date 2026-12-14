package br.com.graduaai.dto;

import java.util.UUID;

public record SavedPlanResponse(UUID id, String course, String curriculum, boolean created) {
}
