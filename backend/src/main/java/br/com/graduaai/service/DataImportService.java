package br.com.graduaai.service;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.graduaai.config.GraduaProperties;
import br.com.graduaai.model.DataImport;
import br.com.graduaai.model.ImportStatus;
import br.com.graduaai.repository.DataImportRepository;
import br.com.graduaai.service.support.DatasetReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataImportService {
	private final GraduaProperties properties;
	private final DataImportRepository imports;
	private final DatasetReader reader;
	private final CatalogImporter importer;
	private final Clock clock;

	public Optional<DataImport> current() {
		return imports.findFirstByStatusOrderByImportedAtDesc(ImportStatus.COMPLETED);
	}

	public DataImport importVersion(String version) {
		var url = properties.data().baseUrl().replace("{version}", version);
		var record = imports.save(new DataImport(version, Instant.now(clock)));
		try {
			var counts = importer.syncCatalog(reader.read(URI.create(url)));
			record.complete(counts.courses(), counts.components());
			log.info("Dados importados da versão {}", version);
		} catch (RuntimeException e) {
			// a transação do catálogo foi desfeita: o site segue com a versão anterior
			record.fail(e.getMessage());
			log.error("Falha ao importar a versão {} de {}; o catálogo anterior foi mantido", version, url, e);
		}
		return imports.save(record);
	}
}
