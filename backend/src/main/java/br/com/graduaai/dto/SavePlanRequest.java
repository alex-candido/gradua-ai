package br.com.graduaai.dto;

import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record SavePlanRequest(
		@NotBlank String course,
		String curriculum,
		@NotBlank @Pattern(regexp = "^\\d{4}\\.[12]$", message = "{validation.term.code}") String entry,
		List<String> done,
		Map<String, @Positive Integer> activityHours,
		String track,
		@Positive Integer maxHours,
		@Positive Integer maxCourses) {

	public List<String> doneOrEmpty() {
		return done == null ? List.of() : done;
	}

	public Map<String, Integer> activityHoursOrEmpty() {
		return activityHours == null ? Map.of() : activityHours;
	}
}
