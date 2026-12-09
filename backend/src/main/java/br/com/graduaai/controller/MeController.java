package br.com.graduaai.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.config.AuthenticatedUser;
import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.dto.ChangePasswordRequest;
import br.com.graduaai.dto.MeResponse;
import br.com.graduaai.dto.UpdateProfileRequest;
import br.com.graduaai.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
@Tag(name = "Minha conta", description = "Dados da conta do usuário logado")
@RestController
@RequestMapping(ApiPaths.API + "/me")
public class MeController {

	private final AccountService accountService;

	public MeController(AccountService accountService) {
		this.accountService = accountService;
	}

	@Operation(summary = "Usuário logado, com roles, authorities e formas de login")
	@GetMapping
	public MeResponse me(@AuthenticationPrincipal AuthenticatedUser me) {
		return accountService.getMe(me.getUserId());
	}

	@Operation(summary = "Atualiza nome e telefone (campos nulos não mudam)")
	@PatchMapping
	public MeResponse updateProfile(@AuthenticationPrincipal AuthenticatedUser me,
			@Valid @RequestBody UpdateProfileRequest body) {
		return accountService.updateProfile(me.getUserId(), body);
	}

	@Operation(summary = "Troca a senha (exige a senha atual)")
	@PutMapping("/password")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void changePassword(@AuthenticationPrincipal AuthenticatedUser me,
			@Valid @RequestBody ChangePasswordRequest body) {
		accountService.changePassword(me.getUserId(), body);
	}
}
