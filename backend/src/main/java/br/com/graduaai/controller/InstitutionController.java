package br.com.graduaai.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.dto.InstitutionDetail;
import br.com.graduaai.dto.InstitutionSummary;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPaths.API + "/institutions")
@Tag(name = "Instituições")
@RequiredArgsConstructor
public class InstitutionController {
	private final CatalogService catalog;

	// GET /api/v1/institutions?q=ufc&category=federal&uf=CE
	@GetMapping
	@Operation(summary = "Busca instituições")
	public List<InstitutionSummary> index(@RequestParam(required = false) String q,
			@RequestParam(required = false) String category, @RequestParam(required = false) String uf) {
		return catalog.search(q, category, uf);
	}

	// GET /api/v1/institutions/ufc
	@GetMapping("/{slug}")
	@Operation(summary = "A instituição com campi e cursos")
	public InstitutionDetail show(@PathVariable String slug) {
		return catalog.find(slug).orElseThrow(() -> new NotFoundException("institution.not-found"));
	}
}
