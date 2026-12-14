package br.com.graduaai.controller.support;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import br.com.graduaai.config.AuthenticatedUser;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

// Conta arquivada só lê o /me e resgata até a pessoa escolher "Manter minha conta" (spec A3, seção 9).
@Component
@RequiredArgsConstructor
public class ArchivedAccountInterceptor implements HandlerInterceptor {
	private final UserRepository users;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		var path = request.getRequestURI();
		if ((path.endsWith("/me") && "GET".equals(request.getMethod())) || path.endsWith("/me/restore")) {
			return true;
		}
		var auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof AuthenticatedUser me
				&& users.existsByIdAndArchivedAtIsNotNull(me.getUserId())) {
			throw new BusinessException(HttpStatus.FORBIDDEN, "account.archived");
		}
		return true;
	}
}
