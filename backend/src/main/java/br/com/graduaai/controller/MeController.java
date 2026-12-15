package br.com.graduaai.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.config.AuthenticatedUser;
import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.dto.ChangePasswordRequest;
import br.com.graduaai.dto.DeleteAccountRequest;
import br.com.graduaai.dto.MeResponse;
import br.com.graduaai.dto.UpdateProfileRequest;
import br.com.graduaai.service.AccountDataService;
import br.com.graduaai.service.AccountEmailService;
import br.com.graduaai.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
@Tag(name = "Minha conta", description = "Dados da conta do usuário logado")
@RestController
@RequestMapping(ApiPaths.API + "/me")
public class MeController {

	private final AccountService accountService;
	private final AccountEmailService accountEmailService;
	private final AccountDataService accountData;

	public MeController(AccountService accountService, AccountEmailService accountEmailService,
			AccountDataService accountData) {
		this.accountService = accountService;
		this.accountEmailService = accountEmailService;
		this.accountData = accountData;
	}

	// POST /api/v1/me/consents
	@Operation(summary = "Aceita a versão atual dos termos de uso e da política de privacidade (guarda data, versão e IP)")
	@PostMapping("/consents")
	public MeResponse acceptConsents(@AuthenticationPrincipal AuthenticatedUser me, HttpServletRequest request) {
		return accountService.acceptConsents(me.getUserId(), request.getRemoteAddr());
	}

	// POST /api/v1/me/email/resend
	@Operation(summary = "Reenvia o e-mail de confirmação")
	@PostMapping("/email/resend")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void resendConfirmation(@AuthenticationPrincipal AuthenticatedUser me) {
		accountEmailService.sendConfirmation(me.getUserId());
	}

	// GET /api/v1/me
	@Operation(summary = "Usuário logado, com roles, authorities e formas de login")
	@GetMapping
	public MeResponse me(@AuthenticationPrincipal AuthenticatedUser me) {
		return accountService.getMe(me.getUserId());
	}

	// PATCH /api/v1/me
	@Operation(summary = "Atualiza o nome")
	@PatchMapping
	public MeResponse updateProfile(@AuthenticationPrincipal AuthenticatedUser me,
			@Valid @RequestBody UpdateProfileRequest body) {
		return accountService.updateProfile(me.getUserId(), body);
	}

	// GET /api/v1/me/export
	@Operation(summary = "Baixa os dados da conta em JSON (conta, aceites, cursos, semestres, cadeiras e planos)")
	@GetMapping("/export")
	public ResponseEntity<Map<String, Object>> export(@AuthenticationPrincipal AuthenticatedUser me) {
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"gradua-ai-meus-dados.json\"")
				.body(accountData.export(me.getUserId()));
	}

	// DELETE /api/v1/me  {"password":"..."} ou {"confirmation":"EXCLUIR"}
	@Operation(summary = "Exclui a conta: arquiva por 30 dias e encerra as sessões; pede a senha, ou \"EXCLUIR\" para quem só entra pelo Google")
	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@AuthenticationPrincipal AuthenticatedUser me, @RequestBody DeleteAccountRequest body,
			HttpServletRequest request) {
		accountData.delete(me.getUserId(), body);
		var session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
	}

	// POST /api/v1/me/restore
	@Operation(summary = "Resgata a conta arquivada (\"Manter minha conta\")")
	@PostMapping("/restore")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void restore(@AuthenticationPrincipal AuthenticatedUser me) {
		accountData.restore(me.getUserId());
	}

	// PUT /api/v1/me/password
	@Operation(summary = "Troca a senha (exige a senha atual)")
	@PutMapping("/password")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void changePassword(@AuthenticationPrincipal AuthenticatedUser me,
			@Valid @RequestBody ChangePasswordRequest body) {
		accountService.changePassword(me.getUserId(), body);
	}
}
