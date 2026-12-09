package br.com.graduaai.dto;

import br.com.graduaai.model.Course;

public record CourseSummary(String slug, String name, String institutionAcronym, String campusName) {
	public static CourseSummary of(Course course) {
		return new CourseSummary(course.getSlug(), course.getName(), course.getInstitution().getAcronym(),
				course.getCampus().getName());
	}
}
