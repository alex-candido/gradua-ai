package br.com.graduaai.dto;

import java.util.Map;

// "Como foi?": passed, failed ou withdrawn por cadeira, mais as horas cumpridas das atividades.
public record TermResultsRequest(Map<String, String> results, Map<String, Integer> activityHours) {
	public Map<String, String> resultsOrEmpty() {
		return results == null ? Map.of() : results;
	}

	public Map<String, Integer> activityHoursOrEmpty() {
		return activityHours == null ? Map.of() : activityHours;
	}
}
