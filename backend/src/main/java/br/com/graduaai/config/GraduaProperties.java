package br.com.graduaai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Validated
@ConfigurationProperties(prefix = "gradua")
public record GraduaProperties(
		@NotNull @Valid Data data,
		@NotBlank(message = "defina a variável de ambiente GRADUA_FRONTEND_URL (endereço do site)") String frontendUrl,
		@Valid Superuser superuser) {
	public record Superuser(String email, String password) {
		@AssertTrue(message = "defina GRADUA_SUPERUSER_EMAIL e GRADUA_SUPERUSER_PASSWORD juntas (senha com 8 caracteres ou mais)")
		public boolean isComplete() {
			return isBlank(email) == isBlank(password) && (isBlank(password) || password.length() >= 8);
		}

		public boolean isEnabled() {
			return !isBlank(email);
		}

		private static boolean isBlank(String value) {
			return value == null || value.isBlank();
		}
	}

	public record Data(
			@NotBlank(message = "defina a variável de ambiente GRADUA_DATA_VERSION (tag ou commit do dados-curriculares)") String version,
			@NotBlank(message = "defina a variável de ambiente GRADUA_DATA_BASE_URL") String baseUrl) {
		public String url() {
			return baseUrl.replace("{version}", version);
		}
	}
}
