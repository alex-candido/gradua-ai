package br.com.graduaai.dto;

import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.Positive;

public record HistoryRequest(List<String> done, Map<String, @Positive Integer> activityHours) {

	public List<String> doneOrEmpty() {
		return done == null ? List.of() : done;
	}

	public Map<String, Integer> activityHoursOrEmpty() {
		return activityHours == null ? Map.of() : activityHours;
	}
}
