package br.com.graduaai.dto;

import java.util.Comparator;
import java.util.List;

import br.com.graduaai.model.Campus;
import br.com.graduaai.model.Course;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.Institution;
import br.com.graduaai.service.support.Text;

public record InstitutionDetail(InstitutionSummary institution, List<CampusCourses> campuses) {

	public record CampusCourses(
			String slug,
			String name,
			String city,
			String state,
			List<CourseCard> courses) {
	}

	public record CourseCard(
			String slug,
			String name,
			String degree,
			String degreeLabel,
			String shift,
			String shiftLabel,
			int standardSemesters,
			int totalHours,
			CurriculumRef current,
			List<CurriculumRef> curricula) {
	}

	public static InstitutionDetail of(Institution institution) {
		var campuses = institution.getCampuses().stream()
				.map(InstitutionDetail::campus)
				.toList();

		return new InstitutionDetail(InstitutionSummary.of(institution), campuses);
	}

	private static CampusCourses campus(Campus campus) {
		var courses = campus.getCourses().stream()
				.filter(course -> course.currentCurriculum().isPresent())
				.map(InstitutionDetail::course)
				.toList();

		return new CampusCourses(campus.getSlug(), campus.getName(), campus.getCity(), campus.getState(), courses);
	}

	private static CourseCard course(Course course) {
		var current = course.currentCurriculum().orElseThrow();

		var curricula = course.getCurricula().stream()
				.sorted(Comparator.comparing(Curriculum::getCode).reversed())
				.map(CurriculumRef::of)
				.toList();

		return new CourseCard(
				course.getPublicSlug(),
				course.getName(),
				Text.value(course.getDegree()),
				course.getDegree().getLabel(),
				Text.value(course.getShift()),
				course.getShift().getLabel(),
				current.getStandardSemesters(),
				current.getLimits().totalMinHours(),
				CurriculumRef.of(current),
				curricula);
	}
}
