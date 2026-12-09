package br.com.graduaai.service.mail;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import br.com.graduaai.config.GraduaProperties;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class MailConfig {
	@Bean
	MailSender mailSender(GraduaProperties properties) {
		var mail = properties.mail();
		if (mail == null || !mail.isEnabled()) {
			return m -> log.info("E-mail para {} ({}):\n{}", m.to(), m.subject(), m.text());
		}
		var client = RestClient.builder().baseUrl("https://api.resend.com")
				.defaultHeader("Authorization", "Bearer " + mail.resendApiKey()).build();
		return m -> {
			try {
				client.post().uri("/emails").body(new ResendEmail(mail.from(), m.to(), m.subject(), m.text()))
						.retrieve().toBodilessEntity();
			} catch (RuntimeException e) {
				log.error("Falha ao enviar e-mail para {} ({}): {}", m.to(), m.subject(), e.getMessage());
			}
		};
	}

	record ResendEmail(String from, String to, String subject, String text) {
	}
}
