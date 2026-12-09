package br.com.graduaai.dto;

import br.com.graduaai.model.Institution;
import br.com.graduaai.service.support.Text;

public record InstitutionSummary(
		String slug,
		String acronym,
		String name,
		String category,
		String categoryLabel,
		String categoryPlural,
		String organization,
		String city,
		String state,
		int courseCount) {

	public static InstitutionSummary of(Institution institution) {
		var category = institution.getCategory();

		int courseCount = (int) institution.getCampuses().stream()
				.flatMap(campus -> campus.getCourses().stream())
				.filter(course -> course.currentCurriculum().isPresent())
				.count();

		return new InstitutionSummary(
				institution.getSlug(),
				institution.getAcronym(),
				institution.getName(),
				Text.value(category),
				category.getLabel(),
				category.getPluralLabel(),
				institution.getOrganization().getLabel(),
				institution.getCity(),
				institution.getState(),
				courseCount);
	}
}
