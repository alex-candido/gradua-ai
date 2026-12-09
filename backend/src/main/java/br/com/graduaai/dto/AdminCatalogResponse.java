package br.com.graduaai.dto;

import java.util.List;

public record AdminCatalogResponse(CatalogVersionResponse version, long removedComponents, List<AdminCourseResponse> courses) {
}
