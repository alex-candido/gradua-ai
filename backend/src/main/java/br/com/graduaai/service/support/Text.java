package br.com.graduaai.service.support;

import java.text.Normalizer;

public final class Text {
	private Text() {
	}

	public static String plain(String text) {
		return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
	}

	public static String value(Enum<?> e) {
		return e.name().toLowerCase().replace('_', '-');
	}

	public static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
