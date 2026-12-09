package br.com.graduaai.service.support;

import java.util.Collection;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Stream;

public record PlanChange(Kind kind, String code, int term, String raw) {
	public enum Kind { SKIP, ADD }

	public static Stream<PlanChange> parseAll(Kind kind, Collection<String> values) {
		return new TreeSet<>(values).stream().flatMap(value -> parse(kind, value).stream());
	}

	private static Optional<PlanChange> parse(Kind kind, String value) {
		int at = value.lastIndexOf('-');
		if (at < 1 || !value.substring(at + 1).matches("\\d{1,2}")) {
			return Optional.empty();
		}
		var code = value.substring(0, at);
		var term = Integer.parseInt(value.substring(at + 1));

		return Optional.of(new PlanChange(kind, code, term, value));
	}
}
