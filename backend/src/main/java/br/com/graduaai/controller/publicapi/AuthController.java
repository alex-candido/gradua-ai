package br.com.graduaai.controller.publicapi;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.config.AuthenticatedUser;
import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.dto.LoginRequest;
import br.com.graduaai.dto.MeResponse;
import br.com.graduaai.dto.RegisterRequest;
import br.com.graduaai.dto.AuthProvidersResponse;
import br.com.graduaai.dto.ForgotPasswordRequest;
import br.com.graduaai.dto.ResetPasswordRequest;
import br.com.graduaai.dto.TokenRequest;
import br.com.graduaai.service.AccountEmailService;
import br.com.graduaai.service.AccountService;
import br.com.graduaai.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
@Tag(name = "Autenticação", description = "Cadastro e login por e-mail e senha. O login com Google começa em /oauth2/authorization/google.")
@RestController
@RequestMapping(ApiPaths.API + "/public/auth")
public class AuthController {

	private final AuthService authService;
	private final AccountService accountService;
	private final AccountEmailService accountEmailService;
	private final ObjectProvider<ClientRegistrationRepository> googleClient;
	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository securityContextRepository;
	private final SessionAuthenticationStrategy sessionStrategy = new ChangeSessionIdAuthenticationStrategy();

	public AuthController(AuthService authService, AccountService accountService, AccountEmailService accountEmailService,
			ObjectProvider<ClientRegistrationRepository> googleClient,
			AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {
		this.authService = authService;
		this.accountService = accountService;
		this.accountEmailService = accountEmailService;
		this.googleClient = googleClient;
		this.authenticationManager = authenticationManager;
		this.securityContextRepository = securityContextRepository;
	}
	// POST /api/v1/public/auth/register
	@Operation(summary = "Cria uma conta com e-mail e senha e já entra (cria a sessão)")
	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public MeResponse register(@Valid @RequestBody RegisterRequest body, HttpServletRequest request,
			HttpServletResponse response) {
		var user = authService.register(body, request.getRemoteAddr());
		accountEmailService.sendConfirmation(user.getId());
		authenticate(user.getEmail(), body.password(), request, response);
		return accountService.getMe(user.getId());
	}

	// POST /api/v1/public/auth/login
	@Operation(summary = "Entra com e-mail e senha (cria a sessão em cookie)")
	@PostMapping("/login")
	public MeResponse login(@Valid @RequestBody LoginRequest body, HttpServletRequest request,
			HttpServletResponse response) {
		var authentication = authenticate(body.email(), body.password(), request, response);
		var userId = ((AuthenticatedUser) authentication.getPrincipal()).getUserId();
		accountService.recordLogin(userId);
		return accountService.getMe(userId);
	}
	// GET /api/v1/public/auth/providers
	@Operation(summary = "Formas de login ligadas neste ambiente")
	@GetMapping("/providers")
	public AuthProvidersResponse providers() {
		return new AuthProvidersResponse(googleClient.getIfAvailable() != null);
	}

	// POST /api/v1/public/auth/password/forgot
	@Operation(summary = "Envia o link para criar uma nova senha (responde igual se o e-mail não existir)")
	@PostMapping("/password/forgot")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void forgotPassword(@Valid @RequestBody ForgotPasswordRequest body) {
		accountEmailService.sendPasswordReset(body.email());
	}

	// POST /api/v1/public/auth/password/reset
	@Operation(summary = "Cria a nova senha com o token do e-mail e encerra as sessões abertas")
	@PostMapping("/password/reset")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void resetPassword(@Valid @RequestBody ResetPasswordRequest body) {
		accountEmailService.resetPassword(body.token(), body.newPassword());
	}

	// POST /api/v1/public/auth/email/confirm
	@Operation(summary = "Confirma o e-mail com o token do e-mail")
	@PostMapping("/email/confirm")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void confirmEmail(@Valid @RequestBody TokenRequest body) {
		accountEmailService.confirmEmail(body.token());
	}

	private Authentication authenticate(String email, String password, HttpServletRequest request,
			HttpServletResponse response) {
		var authentication = authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(email.trim(), password));

		sessionStrategy.onAuthentication(authentication, request, response);		var context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
		securityContextRepository.saveContext(context, request, response);
		return authentication;
	}
}
