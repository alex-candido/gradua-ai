package br.com.graduaai.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.config.AuthenticatedUser;
import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.controller.support.DraftCookie;
import br.com.graduaai.dto.DraftCreateRequest;
import br.com.graduaai.dto.DraftUpdateRequest;
import br.com.graduaai.dto.PlanDetailResponse;
import br.com.graduaai.dto.SavedPlanResponse;
import br.com.graduaai.service.PlanSaveService;
import br.com.graduaai.service.PlanService;
import br.com.graduaai.service.support.DraftOwner;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Rascunho do plano", description = "O curso que o passo a passo vai montando, antes de salvar na conta")
@RestController
@RequestMapping(ApiPaths.API)
@RequiredArgsConstructor
public class DraftController {
	private final PlanSaveService planSave;
	private final PlanService plans;
	private final DraftCookie cookie;

	// POST /api/v1/public/drafts  {"course":"ufc-pici-ciencia-da-computacao","curriculum":"2024.1"}
	@Operation(summary = "Começa um rascunho no curso escolhido; sem login, entrega o cookie do navegador dono")
	@PostMapping("/public/drafts")
	@ResponseStatus(HttpStatus.CREATED)
	public PlanDetailResponse create(@AuthenticationPrincipal AuthenticatedUser me, @Valid @RequestBody DraftCreateRequest body,
			HttpServletRequest request, HttpServletResponse response) {
		var owner = me != null ? new DraftOwner(me.getUserId(), cookie.hash(request))
				: new DraftOwner(null, cookie.hashOrIssue(request, response));
		var id = planSave.createDraft(owner, body);
		return plans.draft(owner, id);
	}

	// GET /api/v1/public/drafts/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10
	@Operation(summary = "As respostas do rascunho e o plano calculado")
	@GetMapping("/public/drafts/{publicId}")
	public PlanDetailResponse get(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			HttpServletRequest request) {
		return plans.draft(owner(me, request), publicId);
	}

	// PATCH /api/v1/public/drafts/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10  {"entry":"2024.1","history":{"done":["CK0211"]}}
	@Operation(summary = "Grava as respostas de um passo; cada grupo enviado substitui o anterior")
	@PatchMapping("/public/drafts/{publicId}")
	public PlanDetailResponse update(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@Valid @RequestBody DraftUpdateRequest body, HttpServletRequest request) {
		var owner = owner(me, request);
		planSave.updateDraft(owner, publicId, body);
		return plans.draft(owner, publicId);
	}

	// POST /api/v1/me/drafts/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/save?replace=true
	@Operation(summary = "O rascunho vira curso da conta; replace=true encerra o curso ativo da mesma estrutura")
	@PostMapping("/me/drafts/{publicId}/save")
	public SavedPlanResponse save(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@RequestParam(defaultValue = "false") boolean replace, HttpServletRequest request) {
		return planSave.saveDraft(owner(me, request), publicId, replace);
	}

	private DraftOwner owner(AuthenticatedUser me, HttpServletRequest request) {
		return new DraftOwner(me == null ? null : me.getUserId(), cookie.hash(request));
	}
}
