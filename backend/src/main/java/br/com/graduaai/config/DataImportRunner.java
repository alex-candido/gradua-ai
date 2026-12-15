package br.com.graduaai.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import br.com.graduaai.service.DataImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Order(10)
@RequiredArgsConstructor
public class DataImportRunner implements ApplicationRunner {
	private final GraduaProperties properties;
	private final DataImportService dataImports;

	@Override
	public void run(ApplicationArguments args) {
		var version = properties.data().version();
		if (dataImports.current().filter(last -> last.getVersion().equals(version)).isPresent()) {
			log.info("Dados na versão {}: nada a importar", version);
			return;
		}
		dataImports.importVersion(version);
	}
}
