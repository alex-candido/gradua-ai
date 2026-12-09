package br.com.graduaai.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
@Configuration(proxyBeanMethods = false)
@ConditionalOnExpression("!'${gradua.google.client-id:}'.isBlank()")
class GoogleClientConfig {

	@Bean
	ClientRegistrationRepository clientRegistrationRepository(GraduaProperties properties) {
		var google = CommonOAuth2Provider.GOOGLE.getBuilder("google")
				.clientId(properties.google().clientId())
				.clientSecret(properties.google().clientSecret())
				.redirectUri(properties.frontendUrl() + "/login/oauth2/code/{registrationId}")
				.build();
		return new InMemoryClientRegistrationRepository(google);
	}
}
