package br.com.graduaai.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.context.annotation.Configuration;

class GraduaPropertiesTest {
	@Configuration(proxyBeanMethods = false)
	@EnableConfigurationProperties(GraduaProperties.class)
	static class PropertiesOnly {
	}

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
			.withUserConfiguration(PropertiesOnly.class)
			.withPropertyValues("gradua.data.base-url=https://cdn.example/{version}/", "gradua.frontend-url=http://localhost:3000");

	@Test
	void shouldBuildTheDataUrlFromTheVersion() {
		runner.withPropertyValues("gradua.data.version=v2026.12").run(context ->
				assertThat(context.getBean(GraduaProperties.class).data().url())
						.isEqualTo("https://cdn.example/v2026.12/"));
	}

	@Test
	void shouldNotStartWithoutDataVersionAndShouldNameTheVariable() {
		runner.withPropertyValues("gradua.data.version=").run(context ->
				assertThat(context).hasFailed().getFailure().rootCause()
						.hasMessageContaining("GRADUA_DATA_VERSION"));
	}

	@Test
	void shouldNotStartWithOnlyTheSuperuserEmail() {
		runner.withPropertyValues("gradua.data.version=v1", "gradua.superuser.email=a@b.c")
				.run(context -> assertThat(context).hasFailed().getFailure().rootCause()
						.hasMessageContaining("GRADUA_SUPERUSER_PASSWORD"));
	}
}
