package br.com.graduaai.dto;

import java.util.Comparator;
import java.util.List;

import br.com.graduaai.model.Campus;
import br.com.graduaai.model.ClassSlot;
import br.com.graduaai.model.Course;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.Institution;
import br.com.graduaai.service.support.Text;

public record InstitutionDetail(InstitutionSummary institution, List<CampusCourses> campuses, List<ClassSlotView> classSlots) {
	// Um horário do quadro do SIGAA: turno M, T ou N, número 1–6, início e fim (HH:mm).
	public record ClassSlotView(String shift, int slot, String startsAt, String endsAt) {
		public static ClassSlotView of(ClassSlot slot) {
			return new ClassSlotView(slot.getShift().getLetter(), slot.getSlot(), slot.getStartsAt().toString(),
					slot.getEndsAt().toString());
		}
	}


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

	public static InstitutionDetail of(Institution institution, List<ClassSlot> slots) {
		var campuses = institution.getCampuses().stream()
				.map(InstitutionDetail::campus)
				.toList();

		return new InstitutionDetail(InstitutionSummary.of(institution), campuses, slots.stream().map(ClassSlotView::of).toList());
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
