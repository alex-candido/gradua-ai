package br.com.graduaai.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.config.AuthenticatedUser;
import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.dto.SavePlanRequest;
import br.com.graduaai.dto.SavedPlanResponse;
import br.com.graduaai.service.PlanSaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Meus planos", description = "Cursos e planos do aluno logado")
@RestController
@RequestMapping(ApiPaths.API + "/me/plans")
@RequiredArgsConstructor
public class PlanController {
	private final PlanSaveService planSave;

	// PUT /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10?replace=true
	@Operation(summary = "Salva o passo a passo: cria o curso e o plano, ou atualiza o plano com este id")
	@PutMapping("/{publicId}")
	public SavedPlanResponse save(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@RequestParam(defaultValue = "false") boolean replace, @Valid @RequestBody SavePlanRequest body) {
		return planSave.save(me.getUserId(), publicId, body, replace);
	}

	// POST /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/close
	@Operation(summary = "Encerra o curso deste plano")
	@PostMapping("/{publicId}/close")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void close(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId) {
		planSave.close(me.getUserId(), publicId);
	}
}
