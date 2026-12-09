package br.com.graduaai.config.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ClassPathResource;

public final class CsvFile {
	private static final String SEPARATOR = ";";

	private CsvFile() {
	}

	public static List<Row> read(String path) {
		List<String> lines = lines(path);
		if (lines.isEmpty()) {
			return List.of();
		}
		String[] header = lines.getFirst().split(SEPARATOR, -1);
		List<Row> rows = new ArrayList<>();
		for (int i = 1; i < lines.size(); i++) {
			String[] values = lines.get(i).split(SEPARATOR, -1);
			if (values.length != header.length) {
				throw new IllegalStateException("%s: a linha \"%s\" tem %d colunas, o cabeçalho tem %d"
						.formatted(path, lines.get(i), values.length, header.length));
			}
			Map<String, String> row = new LinkedHashMap<>();
			for (int column = 0; column < header.length; column++) {
				row.put(header[column].trim(), values[column].trim());
			}
			rows.add(new Row(row));
		}
		return rows;
	}

	public static List<Row> parse(String content, String source) {
		var records = records(content);
		if (records.isEmpty()) {
			return List.of();
		}
		var header = records.getFirst();
		List<Row> rows = new ArrayList<>();
		for (var values : records.subList(1, records.size())) {
			if (values.size() != header.size()) {
				throw new IllegalStateException("%s: a linha %s tem %d colunas, o cabeçalho tem %d"
						.formatted(source, values, values.size(), header.size()));
			}
			Map<String, String> row = new LinkedHashMap<>();
			for (int column = 0; column < header.size(); column++) {
				row.put(header.get(column).trim(), values.get(column).trim());
			}
			rows.add(new Row(row));
		}
		return rows;
	}

	private static List<List<String>> records(String content) {
		List<List<String>> records = new ArrayList<>();
		List<String> fields = new ArrayList<>();
		var field = new StringBuilder();
		boolean quoted = false;
		for (int i = 0; i < content.length(); i++) {
			char c = content.charAt(i);
			if (quoted) {
				if (c == '"' && i + 1 < content.length() && content.charAt(i + 1) == '"') {
					field.append('"');
					i++;
				} else if (c == '"') {
					quoted = false;
				} else {
					field.append(c);
				}
			} else if (c == '"') {
				quoted = true;
			} else if (c == ',') {
				fields.add(field.toString());
				field.setLength(0);
			} else if (c == '\n' || c == '\r') {
				if (c == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
					i++;
				}
				fields.add(field.toString());
				field.setLength(0);
				if (!(fields.size() == 1 && fields.getFirst().isBlank())) {
					records.add(fields);
				}
				fields = new ArrayList<>();
			} else {
				field.append(c);
			}
		}
		fields.add(field.toString());
		if (!(fields.size() == 1 && fields.getFirst().isBlank())) {
			records.add(fields);
		}
		return records;
	}

	public record Row(Map<String, String> values) {
		public Row with(Map<String, String> parentKeys) {
			Map<String, String> merged = new LinkedHashMap<>(parentKeys);
			merged.putAll(values);
			return new Row(merged);
		}

		public String get(String column) {
			return values.get(column);
		}

		public String textOrNull(String column) {
			return get(column).isEmpty() ? null : get(column);
		}

		public int number(String column) {
			return Integer.parseInt(get(column));
		}

		public Integer numberOrNull(String column) {
			return get(column).isEmpty() ? null : number(column);
		}

		public <E extends Enum<E>> E option(Class<E> type, String column) {
			return Enum.valueOf(type, get(column));
		}
	}

	private static List<String> lines(String path) {
		try (var input = new ClassPathResource(path).getInputStream()) {
			return new String(input.readAllBytes(), StandardCharsets.UTF_8).lines()
					.filter(line -> !line.isBlank() && !line.startsWith("#"))
					.toList();
		} catch (IOException e) {
			throw new UncheckedIOException("Não foi possível ler o seed " + path, e);
		}
	}
}
