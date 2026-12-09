package br.com.graduaai.service.support;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.NoSuchFileException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import br.com.graduaai.config.support.CsvFile;
import br.com.graduaai.config.support.CsvFile.Row;

@Component
public class DatasetReader {
	// o jsDelivr derruba conexões quando centenas de arquivos são pedidos ao mesmo tempo
	private static final int PARALLEL_READS = 8;
	private static final int ATTEMPTS = 3;

	private final Semaphore reads = new Semaphore(PARALLEL_READS);

	public Dataset read(URI base) {
		var root = base.toString().endsWith("/") ? base : URI.create(base + "/");
		var institutions = file(root, "data/institutions.csv")
				.orElseThrow(() -> new DatasetNotFoundException("Sem data/institutions.csv em " + root));
		var dataset = new Collected();
		dataset.institutions.addAll(institutions);
		for (var institution : institutions) {
			readInstitution(root, institution.get("slug"), dataset);
		}
		return dataset.toDataset();
	}

	private void readInstitution(URI root, String inst, Collected dataset) {
		var keys = Map.of("institution_slug", inst);
		dataset.campuses.addAll(rows(root, "data/%s/campuses.csv".formatted(inst), keys));
		dataset.components.addAll(rows(root, "data/%s/components.csv".formatted(inst), keys));
		dataset.equivalences.addAll(rows(root, "data/%s/equivalences.csv".formatted(inst), keys));
		var courses = rows(root, "data/%s/courses.csv".formatted(inst), keys).stream()
				.map(course -> rename(course, "campus", "campus_slug"))
				.toList();
		dataset.courses.addAll(courses);

		// ~6 arquivos por curso: buscar em paralelo encurta a subida quando a fonte é o jsDelivr
		try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
			List<Future<Collected>> parts = courses.stream()
					.map(course -> executor.submit(() -> readCourse(root, course)))
					.toList();
			for (var part : parts) {
				dataset.addAll(part.get());
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException(e);
		} catch (ExecutionException e) {
			throw e.getCause() instanceof RuntimeException runtime ? runtime : new IllegalStateException(e.getCause());
		}
	}

	private Collected readCourse(URI root, Row course) {
		var part = new Collected();
		var courseKeys = Map.of(
				"institution_slug", course.get("institution_slug"),
				"campus_slug", course.get("campus_slug"),
				"course_slug", course.get("slug"));
		var folder = "%s/courses/%s".formatted(course.get("institution_slug"), course.get("slug"));
		for (var curriculum : rows(root, "data/%s/curricula.csv".formatted(folder), courseKeys)) {
			part.curricula.add(curriculum);
			var keys = new LinkedHashMap<>(courseKeys);
			keys.put("curriculum_code", curriculum.get("code"));
			var dir = "%s/%s".formatted(folder, curriculum.get("code"));
			part.curriculumComponents.addAll(rows(root, "data/%s/components.csv".formatted(dir), keys));
			part.prerequisites.addAll(rows(root, "data/%s/prerequisites.csv".formatted(dir), keys));
			part.suggestedPrerequisites.addAll(rows(root, "curation/%s/prerequisites.csv".formatted(dir), keys));
			var members = rows(root, "curation/%s/track-components.csv".formatted(dir), keys).stream()
					.collect(Collectors.groupingBy(row -> row.get("track"),
							Collectors.mapping(row -> row.get("component_code"), Collectors.joining(" "))));
			for (var track : rows(root, "curation/%s/tracks.csv".formatted(dir), keys)) {
				part.tracks.add(track.with(Map.of("components", members.getOrDefault(track.get("slug"), ""))));
			}
		}
		return part;
	}

	private static Row rename(Row row, String from, String to) {
		var values = new LinkedHashMap<String, String>();
		row.values().forEach((key, value) -> values.put(key.equals(from) ? to : key, value));
		return new Row(values);
	}

	private List<Row> rows(URI root, String path, Map<String, String> keys) {
		return file(root, path).orElse(List.of()).stream().map(row -> row.with(keys)).toList();
	}

	private Optional<List<Row>> file(URI root, String path) {
		reads.acquireUninterruptibly();
		try {
			for (int attempt = 1; ; attempt++) {
				try (var input = root.resolve(path).toURL().openStream()) {
					return Optional.of(CsvFile.parse(new String(input.readAllBytes(), StandardCharsets.UTF_8), path));
				} catch (FileNotFoundException | NoSuchFileException e) {
					return Optional.empty();
				} catch (IOException e) {
					if (attempt == ATTEMPTS) {
						throw new UncheckedIOException("Não foi possível ler " + root.resolve(path), e);
					}
				}
			}
		} finally {
			reads.release();
		}
	}

	private static final class Collected {
		final List<Row> institutions = new ArrayList<>();
		final List<Row> campuses = new ArrayList<>();
		final List<Row> components = new ArrayList<>();
		final List<Row> equivalences = new ArrayList<>();
		final List<Row> courses = new ArrayList<>();
		final List<Row> curricula = new ArrayList<>();
		final List<Row> curriculumComponents = new ArrayList<>();
		final List<Row> prerequisites = new ArrayList<>();
		final List<Row> suggestedPrerequisites = new ArrayList<>();
		final List<Row> tracks = new ArrayList<>();

		void addAll(Collected other) {
			curricula.addAll(other.curricula);
			curriculumComponents.addAll(other.curriculumComponents);
			prerequisites.addAll(other.prerequisites);
			suggestedPrerequisites.addAll(other.suggestedPrerequisites);
			tracks.addAll(other.tracks);
		}

		Dataset toDataset() {
			return new Dataset(institutions, campuses, components, equivalences, courses, curricula,
					curriculumComponents, prerequisites, suggestedPrerequisites, tracks);
		}
	}
}
