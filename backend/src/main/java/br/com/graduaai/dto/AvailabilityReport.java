package br.com.graduaai.dto;

import java.util.List;

public record AvailabilityReport(List<ComponentView> available, List<ComponentView> blocked) {
}
