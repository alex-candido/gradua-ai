package br.com.graduaai.service.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import br.com.graduaai.config.support.CsvFile;

/** Ícone (Lucide) e cor de cada curso: os do course-appearance.csv ou os da área do curso. */
@Component
public class CourseAppearance {
	public record Look(String icon, String color) {
	}

	private record Area(List<String> words, Look look) {
	}

	private static final List<Area> AREAS = List.of(
			new Area(List.of("computacao", "software", "sistemas", "dados", "redes", "ciberseguranca", "inteligencia artificial",
					"teleinformatica", "midias digitais", "seguranca da informacao", "design digital"),
					new Look("cpu", "#1f5fbf")),
			new Area(List.of("engenharia"), new Look("hard-hat", "#b45309")),
			new Area(List.of("medicina", "odontologia", "enfermagem", "farmacia", "fisioterapia", "psicologia", "nutricao",
					"fonoaudiologia", "educacao fisica"), new Look("heart-pulse", "#be185d")));
	private static final Look OTHER = new Look("graduation-cap", "#6d28d9");

	private final Map<String, Look> listed;

	public CourseAppearance() {
		try (var input = new ClassPathResource("course-appearance.csv").getInputStream()) {
			listed = CsvFile.parse(new String(input.readAllBytes(), StandardCharsets.UTF_8), "course-appearance.csv")
					.stream()
					.collect(Collectors.toMap(row -> row.get("slug"), row -> new Look(row.get("icon"), row.get("color"))));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public Look of(String slug, String name) {
		var look = listed.get(slug);
		if (look != null) {
			return look;
		}
		var plain = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
		return AREAS.stream()
				.filter(area -> area.words().stream().anyMatch(plain::contains))
				.map(Area::look)
				.findFirst()
				.orElse(OTHER);
	}
}
