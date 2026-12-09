package br.com.graduaai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GraduaAiApplication {
	public static void main(String[] args) {
		SpringApplication.run(GraduaAiApplication.class, args);
	}
}
