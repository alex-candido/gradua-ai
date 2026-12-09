package br.com.graduaai.dto;

import java.util.Comparator;
import java.util.List;

import br.com.graduaai.model.Activity;
import br.com.graduaai.model.Course;
import br.com.graduaai.model.CurricularComponent;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.Track;
import io.swagger.v3.oas.annotations.media.Schema;

public record CurriculumDetail(
		String slug,
		String code,
		CourseInfo course,
		Curriculum.HourLimits limits,
		int standardSemesters,
		int minSemesters,
		int maxSemesters,
		List<CurriculumRef> curricula,
		List<CurriculumItem> components,
		List<TrackView> tracks) {

	public record CourseInfo(
			String slug,
			String name,
			String degree,
			String shift,
			String institutionSlug,
			String institutionAcronym,
			String institutionName,
			String campusSlug,
			String campusName,
			String campusCity,
			String campusState) {
	}

	public record CurriculumItem(
			String code,
			String name,
			int hours,
			String kind,
			boolean mandatory,
			boolean activity,
			boolean scheduledInTerms,
			@Schema(nullable = true) Integer suggestedTerm,
			List<String> prerequisites,
			List<String> suggestedPrerequisites) {
	}

	public record TrackView(
			String slug,
			String name,
			@Schema(nullable = true) String description,
			List<String> components) {
	}

	public static CurriculumDetail of(Curriculum curriculum) {
		var course = curriculum.getCourse();

		var curricula = course.getCurricula().stream()
				.sorted(Comparator.comparing(Curriculum::getCode).reversed())
				.map(CurriculumRef::of)
				.toList();

		var components = curriculum.getComponents().stream()
				.map(CurriculumDetail::item)
				.toList();

		var tracks = curriculum.getTracks().stream()
				.map(CurriculumDetail::track)
				.toList();

		return new CurriculumDetail(
				curriculum.getPublicSlug(),
				curriculum.getCode(),
				courseInfo(course),
				curriculum.getLimits(),
				curriculum.getStandardSemesters(),
				curriculum.getMinSemesters(),
				curriculum.getMaxSemesters(),
				curricula,
				components,
				tracks);
	}

	private static CourseInfo courseInfo(Course course) {
		var campus = course.getCampus();
		var institution = course.getInstitution();

		return new CourseInfo(
				course.getPublicSlug(),
				course.getName(),
				course.getDegree().getLabel(),
				course.getShift().getLabel(),
				institution.getSlug(),
				institution.getAcronym(),
				institution.getName(),
				campus.getSlug(),
				campus.getName(),
				campus.getCity(),
				campus.getState());
	}

	private static CurriculumItem item(CurriculumComponent item) {
		var component = item.getComponent();

		var prerequisites = item.getPrerequisites().stream()
				.map(CurricularComponent::getCode)
				.sorted()
				.toList();

		var suggested = item.getSuggestedPrerequisites().stream()
				.map(CurricularComponent::getCode)
				.sorted()
				.toList();

		return new CurriculumItem(
				component.getCode(),
				component.getName(),
				component.getWorkloadHours(),
				component.kindLabel(),
				item.isMandatory(),
				component instanceof Activity,
				component.isScheduledInTerms(),
				item.getSuggestedTerm(),
				prerequisites,
				suggested);
	}

	private static TrackView track(Track track) {
		var components = track.getComponents().stream()
				.map(CurricularComponent::getCode)
				.sorted()
				.toList();

		return new TrackView(track.getSlug(), track.getName(), track.getDescription(), components);
	}
}
