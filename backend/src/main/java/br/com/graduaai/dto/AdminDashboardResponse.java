package br.com.graduaai.dto;

public record AdminDashboardResponse(long users, long students, long admins, long courses, CatalogVersionResponse catalog) {
}
