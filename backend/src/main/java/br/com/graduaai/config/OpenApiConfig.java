package br.com.graduaai.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.media.Schema;

@Configuration
public class OpenApiConfig {
	@Bean
	OpenApiCustomizer allPropertiesRequired() {
		return openApi -> {
			if (openApi.getComponents() != null && openApi.getComponents().getSchemas() != null) {
				openApi.getComponents().getSchemas().values().forEach(OpenApiConfig::requireAll);
			}
		};
	}

	private static void requireAll(Schema<?> schema) {
		if (schema.getProperties() == null) {
			return;
		}
		schema.getProperties().replaceAll((name, property) -> nullableReference(property));
		schema.setRequired(new ArrayList<>(schema.getProperties().keySet()));
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static Schema<?> nullableReference(Schema<?> property) {
		if (property.get$ref() == null || property.getTypes() == null || !property.getTypes().contains("null")) {
			return property;
		}
		var nullable = new Schema<>();
		nullable.setAnyOf((List) List.of(new Schema<>().$ref(property.get$ref()), new Schema<>().types(Set.of("null"))));
		return nullable;
	}
}
