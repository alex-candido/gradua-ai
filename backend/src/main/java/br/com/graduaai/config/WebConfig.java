package br.com.graduaai.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import br.com.graduaai.controller.support.ArchivedAccountInterceptor;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
	private final ArchivedAccountInterceptor archivedAccount;

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(archivedAccount).addPathPatterns("/api/*/me", "/api/*/me/**");
	}

	@Override
	public void configureApiVersioning(ApiVersionConfigurer configurer) {
		configurer
				.usePathSegment(1, path -> path.value().startsWith("/api/"))
				.addSupportedVersions("1");
	}
}
