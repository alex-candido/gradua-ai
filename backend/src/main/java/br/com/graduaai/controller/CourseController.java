package br.com.graduaai.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.controller.support.StudentParams;
import br.com.graduaai.dto.CourseSummary;
import br.com.graduaai.dto.CurriculumDetail;
import br.com.graduaai.dto.PlanView;
import br.com.graduaai.dto.TranscriptCheck;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.service.CatalogService;
import br.com.graduaai.service.CurriculumService;
import br.com.graduaai.service.support.PlanOptions;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPaths.API + "/courses")
@RequiredArgsConstructor
@Tag(name = "Cursos")
public class CourseController {
	private final CatalogService catalog;
	private final CurriculumService curricula;

	// GET /api/v1/courses?q=computacao
	@GetMapping
	@Operation(summary = "Busca cursos por nome, instituição ou campus")
	public List<CourseSummary> index(@RequestParam(required = false) String q) {
		return catalog.searchCourses(q);
	}

	// GET /api/v1/courses/ufc-pici-engenharia-de-computacao?curriculum=2024.1
	@GetMapping("/{slug}")
	@Operation(summary = "O curso com a estrutura escolhida (a vigente se omitida)")
	public CurriculumDetail show(@PathVariable String slug, @RequestParam(required = false) String curriculum) {
		return curricula.detail(slug, curriculum).orElseThrow(CourseController::notFound);
	}

	// GET /api/v1/courses/{slug}/check?curriculum=2024.1&done=CB0704&h.ECP0002=40
	@GetMapping("/{slug}/check")
	@Operation(summary = "Confere o que o aluno marcou")
	public TranscriptCheck check(
			@PathVariable String slug,
			@RequestParam(required = false) String curriculum,
			@RequestParam(required = false) List<String> done,
			@RequestParam Map<String, String> params) {
		return curricula.check(slug, curriculum, StudentParams.done(done), StudentParams.hours(params))
				.orElseThrow(CourseController::notFound);
	}

	// GET /api/v1/courses/{slug}/plan?curriculum=2024.1&done=…&track=ia&hours=320&courses=5&skip=CK0211-1&add=CK0212-2
	@GetMapping("/{slug}/plan")
	@Operation(summary = "Progresso e plano calculados")
	public PlanView plan(
			@PathVariable String slug,
			@RequestParam(required = false) String curriculum,
			@RequestParam(required = false) List<String> done,
			@RequestParam(required = false) String track,
			@RequestParam(required = false) Integer hours,
			@RequestParam(required = false) Integer courses,
			@RequestParam(required = false) List<String> skip,
			@RequestParam(required = false) List<String> add,
			@RequestParam Map<String, String> params) {
		var options = new PlanOptions(
				hours == null ? 0 : hours,
				courses,
				skip == null ? Set.of() : Set.copyOf(skip),
				add == null ? Set.of() : Set.copyOf(add));
		var trackSlug = track == null || track.isBlank() ? null : track;
		return curricula.plan(slug, curriculum, StudentParams.done(done), StudentParams.hours(params), trackSlug, options)
				.orElseThrow(CourseController::notFound);
	}

	private static NotFoundException notFound() {
		return new NotFoundException("course.not-found");
	}
}
