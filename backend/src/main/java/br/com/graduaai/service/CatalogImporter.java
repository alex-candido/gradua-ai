package br.com.graduaai.service;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.config.support.CsvFile.Row;
import br.com.graduaai.model.AcademicOrganization;
import br.com.graduaai.model.Activity;
import br.com.graduaai.model.ActivityType;
import br.com.graduaai.model.AdministrativeCategory;
import br.com.graduaai.model.Campus;
import br.com.graduaai.model.Course;
import br.com.graduaai.model.CurricularComponent;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.Degree;
import br.com.graduaai.model.Discipline;
import br.com.graduaai.model.Institution;
import br.com.graduaai.model.Modality;
import br.com.graduaai.model.Nature;
import br.com.graduaai.model.Shift;
import br.com.graduaai.model.Track;
import br.com.graduaai.model.support.Removable;
import br.com.graduaai.repository.CurricularComponentRepository;
import br.com.graduaai.repository.InstitutionRepository;
import br.com.graduaai.service.support.CourseAppearance;
import br.com.graduaai.service.support.Dataset;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CatalogImporter {
	private static final Logger log = LoggerFactory.getLogger(CatalogImporter.class);

	public record Counts(int courses, int components) {
	}

	private final EntityManager entityManager;
	private final InstitutionRepository institutions;
	private final CurricularComponentRepository components;
	private final CourseAppearance appearance;
	private final Clock clock;

	private final class Sync {
		final Instant now = Instant.now(clock);
		final Set<Removable> seen = new HashSet<>();
		final List<Removable> existing = new ArrayList<>();

		<T extends Removable> T seen(T entity) {
			seen.add(entity);
			entity.setRemovedAt(null);
			return entity;
		}

		void known(Collection<? extends Removable> entities) {
			existing.addAll(entities);
		}

		void markMissingAsRemoved() {
			existing.stream().filter(e -> !seen.contains(e) && !e.isRemoved()).forEach(e -> e.setRemovedAt(now));
		}
	}

	@Transactional
	public Counts syncCatalog(Dataset dataset) {
		var sync = new Sync();
		var institutionsBySlug = syncInstitutions(dataset, sync);
		var campuses = syncCampuses(dataset, institutionsBySlug, sync);
		var catalog = syncComponents(dataset, institutionsBySlug, sync);
		var coursesByKey = syncCourses(dataset, campuses, sync);
		var curricula = syncCurricula(dataset, coursesByKey, sync);
		entityManager.flush();

		var items = buildCurriculumItems(dataset, curricula, catalog);
		int skipped = buildPrerequisites(dataset.prerequisites(), items, catalog, true);
		int skippedSuggested = buildPrerequisites(dataset.suggestedPrerequisites(), items, catalog, false);
		syncTracks(dataset, curricula, catalog, sync);
		sync.markMissingAsRemoved();

		log.info("Catálogo sincronizado: {} instituições, {} campi, {} cadeiras, {} cursos, {} estruturas; "
				+ "pré-requisitos ignorados por cadeira desconhecida: {} oficiais, {} sugeridos",
				institutionsBySlug.size(), campuses.size(), catalog.size(), coursesByKey.size(), curricula.size(),
				skipped, skippedSuggested);
		return new Counts(coursesByKey.size(), catalog.size());
	}

	private Map<String, Institution> syncInstitutions(Dataset dataset, Sync sync) {
		Map<String, Institution> existing = new HashMap<>();
		institutions.findAll().forEach(i -> existing.put(i.getSlug(), i));
		sync.known(existing.values());
		Map<String, Institution> bySlug = new HashMap<>();

		for (var row : dataset.institutions()) {
			var category = row.option(AdministrativeCategory.class, "category");
			var organization = row.option(AcademicOrganization.class, "organization");
			var institution = existing.get(row.get("slug"));
			if (institution == null) {
				institution = institutions.save(new Institution(row.get("slug"), row.get("acronym"), row.get("name"),
						category, organization, row.get("city"), row.get("state")));
			} else {
				institution.update(row.get("acronym"), row.get("name"), category, organization, row.get("city"),
						row.get("state"));
			}
			bySlug.put(institution.getSlug(), sync.seen(institution));
		}
		return bySlug;
	}

	private Map<String, Campus> syncCampuses(Dataset dataset, Map<String, Institution> institutionsBySlug, Sync sync) {
		Map<String, Campus> byKey = new HashMap<>();
		for (var row : dataset.campuses()) {
			var institution = required(institutionsBySlug, row.get("institution_slug"), "campuses.csv: instituição");
			var campus = institution.getCampuses().stream().filter(c -> c.getSlug().equals(row.get("slug"))).findFirst()
					.orElse(null);
			if (campus == null) {
				campus = institution.addCampus(row.get("slug"), row.get("name"), row.get("city"), row.get("state"),
						row.get("country"));
			} else {
				campus.update(row.get("name"), row.get("city"), row.get("state"), row.get("country"));
			}
			byKey.put(institutionKey(row, "slug"), sync.seen(campus));
		}
		institutionsBySlug.values().forEach(i -> sync.known(i.getCampuses()));
		return byKey;
	}

	private Map<String, CurricularComponent> syncComponents(Dataset dataset, Map<String, Institution> institutionsBySlug,
			Sync sync) {
		Map<String, CurricularComponent> existing = new HashMap<>();
		for (var component : components.findAll()) {
			existing.put(key(component.getInstitution().getSlug(), component.getCode()), component);
		}
		sync.known(existing.values());
		Map<String, CurricularComponent> catalog = new HashMap<>();

		for (var row : dataset.components()) {
			var institution = required(institutionsBySlug, row.get("institution_slug"), "components.csv: instituição");
			var code = row.get("code");
			var name = row.get("name");
			var hours = row.number("workload_hours");
			var kind = row.get("kind");
			var component = existing.get(institutionKey(row, "code"));

			if (component == null) {
				component = switch (kind) {
					case "DISCIPLINE" -> new Discipline(code, name, hours);
					case "ACTIVITY" -> new Activity(code, name, hours, row.option(ActivityType.class, "activity_type"));
					default -> throw new IllegalStateException("components.csv: kind desconhecido em " + code);
				};
				component = components.save(institution.addComponent(component));
			} else {
				if (kind.equals("ACTIVITY") != component instanceof Activity) {
					throw new IllegalStateException("components.csv: " + code + " mudou de disciplina para atividade ou o contrário");
				}
				component.update(name, hours);
				if (component instanceof Activity activity) {
					activity.changeType(row.option(ActivityType.class, "activity_type"));
				}
				component.clearEquivalences();
			}
			catalog.put(institutionKey(row, "code"), sync.seen(component));
		}

		for (var row : dataset.equivalences()) {
			var component = required(catalog, institutionKey(row, "component_code"), "equivalences.csv: cadeira");
			component.addEquivalence(row.number("alternative"), row.get("code"));
		}
		return catalog;
	}

	private Map<String, Course> syncCourses(Dataset dataset, Map<String, Campus> campuses, Sync sync) {
		Map<String, Course> byKey = new HashMap<>();
		for (var row : dataset.courses()) {
			var campusKey = institutionKey(row, "campus_slug");
			var campus = required(campuses, campusKey, "courses.csv: campus");
			var slug = String.join("-", row.get("institution_slug"), row.get("campus_slug"), row.get("slug"));
			var look = appearance.of(row.get("slug"), row.get("name"));
			var degree = row.option(Degree.class, "degree");
			var modality = row.option(Modality.class, "modality");
			var shift = row.option(Shift.class, "shift");
			var course = campus.getCourses().stream().filter(c -> c.getSlug().equals(slug)).findFirst().orElse(null);
			if (course == null) {
				course = campus.addCourse(slug, row.get("name"), look.icon(), look.color(), degree, modality, shift);
			} else {
				course.update(row.get("name"), look.icon(), look.color(), degree, modality, shift);
			}
			byKey.put(key(campusKey, row.get("slug")), sync.seen(course));
		}
		campuses.values().forEach(c -> sync.known(c.getCourses()));
		return byKey;
	}

	private Map<String, Curriculum> syncCurricula(Dataset dataset, Map<String, Course> coursesByKey, Sync sync) {
		Map<String, Curriculum> curricula = new HashMap<>();
		for (var row : dataset.curricula()) {
			var course = required(coursesByKey, courseKey(row), "curricula.csv: curso");
			var limits = new Curriculum.HourLimits(
					row.number("total_min_hours"),
					row.number("mandatory_hours"),
					row.number("elective_min_hours"),
					row.number("activity_hours"),
					row.numberOrNull("min_hours_per_term"),
					row.numberOrNull("max_hours_per_term"));
			var current = Boolean.parseBoolean(row.get("current"));
			var curriculum = course.getCurricula().stream().filter(c -> c.getCode().equals(row.get("code"))).findFirst()
					.orElse(null);
			if (curriculum == null) {
				curriculum = course.addCurriculum(row.get("code"), limits, row.number("min_semesters"),
						row.number("max_semesters"), row.number("standard_semesters"));
			}
			curriculum.update(limits, row.number("min_semesters"), row.number("max_semesters"),
					row.number("standard_semesters"), current);
			curriculum.clearComponents();
			curriculum.getTracks().forEach(Track::clearComponents);
			curricula.put(key(courseKey(row), row.get("code")), sync.seen(curriculum));
		}
		coursesByKey.values().forEach(c -> sync.known(c.getCurricula()));
		return curricula;
	}

	private Map<String, CurriculumComponent> buildCurriculumItems(Dataset dataset, Map<String, Curriculum> curricula,
			Map<String, CurricularComponent> catalog) {
		Map<String, CurriculumComponent> items = new HashMap<>();

		for (var row : dataset.curriculumComponents()) {
			var curriculumKey = curriculumKey(row);
			var curriculum = required(curricula, curriculumKey, "curriculum-components.csv: estrutura");
			var component = required(catalog, institutionKey(row, "component_code"), "curriculum-components.csv: cadeira");

			var item = curriculum.include(
					component,
					row.option(Nature.class, "nature"),
					row.numberOrNull("suggested_term"));

			items.put(key(curriculumKey, component.getCode()), item);
		}

		return items;
	}

	private int buildPrerequisites(List<Row> rows, Map<String, CurriculumComponent> items,
			Map<String, CurricularComponent> catalog, boolean official) {
		int skipped = 0;
		for (var row : rows) {
			var item = items.get(key(curriculumKey(row), row.get("component_code")));
			var prerequisite = catalog.get(institutionKey(row, "prerequisite_code"));
			if (item == null || prerequisite == null) {
				skipped++;
			} else if (official) {
				item.addPrerequisite(prerequisite);
			} else {
				item.addSuggestedPrerequisite(prerequisite);
			}
		}
		return skipped;
	}

	private void syncTracks(Dataset dataset, Map<String, Curriculum> curricula, Map<String, CurricularComponent> catalog,
			Sync sync) {
		for (var row : dataset.tracks()) {
			var curriculum = required(curricula, curriculumKey(row), "tracks.csv: estrutura");
			var track = curriculum.findTrack(row.get("slug")).orElse(null);
			if (track == null) {
				track = curriculum.addTrack(row.get("slug"), row.get("name"), row.get("description"));
			} else {
				track.update(row.get("name"), row.get("description"));
			}
			for (var code : row.get("components").split("\\s+")) {
				track.add(required(catalog, key(row.get("institution_slug"), code), "tracks.csv: cadeira"));
			}
			sync.seen(track);
		}
		curricula.values().forEach(c -> sync.known(c.getTracks()));
	}

	private static String institutionKey(Row row, String column) {
		return key(row.get("institution_slug"), row.get(column));
	}

	private static String courseKey(Row row) {
		return key(row.get("institution_slug"), row.get("campus_slug"), row.get("course_slug"));
	}

	private static String curriculumKey(Row row) {
		return key(courseKey(row), row.get("curriculum_code"));
	}

	private static String key(String... parts) {
		return String.join("/", parts);
	}

	private static <T> T required(Map<String, T> map, String key, String what) {
		T value = map.get(key);
		if (value == null) {
			throw new IllegalStateException(what + " \"" + key + "\" não encontrada nos dados");
		}
		return value;
	}
}
