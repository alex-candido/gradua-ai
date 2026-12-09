package br.com.graduaai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Validated
@ConfigurationProperties(prefix = "gradua")
public record GraduaProperties(
		@NotNull @Valid Data data,
		@NotBlank(message = "defina a variável de ambiente GRADUA_FRONTEND_URL (endereço do site)") String frontendUrl) {
	public record Data(
			@NotBlank(message = "defina a variável de ambiente GRADUA_DATA_VERSION (tag ou commit do dados-curriculares)") String version,
			@NotBlank(message = "defina a variável de ambiente GRADUA_DATA_BASE_URL") String baseUrl) {
		public String url() {
			return baseUrl.replace("{version}", version);
		}
	}
}
