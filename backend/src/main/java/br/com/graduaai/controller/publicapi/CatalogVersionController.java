package br.com.graduaai.controller.publicapi;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.dto.CatalogVersionResponse;
import br.com.graduaai.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Catálogo")
@RestController
@RequiredArgsConstructor
public class CatalogVersionController {
	private final AdminService admin;

	// GET /api/v1/public/catalog
	@Operation(summary = "Versão e data da última importação do catálogo")
	@GetMapping(ApiPaths.API + "/public/catalog")
	public ResponseEntity<CatalogVersionResponse> version() {
		var version = admin.catalogVersion();
		return version == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(version);
	}
}
