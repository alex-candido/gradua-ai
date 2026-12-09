package br.com.graduaai.controller.support;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StudentParams {
	private StudentParams() {
	}

	public static List<String> done(List<String> done) {
		return done == null ? List.of() : done.stream().filter(code -> !code.isBlank()).toList();
	}

	public static Map<String, Integer> hours(Map<String, String> params) {
		Map<String, Integer> hours = new HashMap<>();
		params.forEach((key, value) -> {
			if (key.startsWith("h.") && value.matches("\\d{1,4}")) {
				hours.put(key.substring(2), Integer.parseInt(value));
			}
		});
		return hours;
	}
}
