package br.com.graduaai.config;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import br.com.graduaai.model.DataImport;
import br.com.graduaai.model.ImportStatus;
import br.com.graduaai.repository.DataImportRepository;
import br.com.graduaai.service.CatalogImporter;
import br.com.graduaai.service.support.DatasetReader;
import lombok.RequiredArgsConstructor;

/** Na subida, importa a versão de GRADUA_DATA_VERSION se ela ainda não foi importada. */
@Component
@RequiredArgsConstructor
public class DataImportRunner implements ApplicationRunner {
	private static final Logger log = LoggerFactory.getLogger(DataImportRunner.class);

	private final GraduaProperties properties;
	private final DataImportRepository imports;
	private final DatasetReader reader;
	private final CatalogImporter importer;
	private final Clock clock;

	@Override
	public void run(ApplicationArguments args) {
		var version = properties.data().version();
		var last = imports.findFirstByStatusOrderByImportedAtDesc(ImportStatus.COMPLETED);
		if (last.isPresent() && last.get().getVersion().equals(version)) {
			log.info("Dados na versão {}: nada a importar", version);
			return;
		}
		var record = imports.save(new DataImport(version, Instant.now(clock)));
		try {
			var counts = importer.syncCatalog(reader.read(URI.create(properties.data().url())));
			record.complete(counts.courses(), counts.components());
			log.info("Dados importados da versão {}", version);
		} catch (RuntimeException e) {
			// a transação do catálogo foi desfeita: o site segue com a versão anterior
			record.fail(e.getMessage());
			log.error("Falha ao importar a versão {} de {}; o catálogo anterior foi mantido", version,
					properties.data().url(), e);
		}
		imports.save(record);
	}
}
