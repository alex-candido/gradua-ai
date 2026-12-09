package br.com.graduaai.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.model.ImportStatus;
import br.com.graduaai.repository.DataImportRepository;
import br.com.graduaai.service.CatalogImporter;
import br.com.graduaai.service.DataImportService;
import br.com.graduaai.service.support.DatasetReader;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DataImportRunnerTest {
	@Autowired
	DataImportRepository imports;
	@Autowired
	DatasetReader reader;
	@Autowired
	CatalogImporter importer;

	@Test
	void shouldImportTheConfiguredVersionOnStartup() {
		assertThat(imports.findFirstByStatusOrderByImportedAtDesc(ImportStatus.COMPLETED))
				.hasValueSatisfying(i -> assertThat(i.getVersion()).isEqualTo("test"));
	}

	@Test
	void shouldRecordTheFailureAndKeepTheCatalogWhenTheSourceIsMissing() {
		var properties = new GraduaProperties(new GraduaProperties.Data("v-inexistente", "file:/nao-existe/{version}/"), "http://localhost:3000", null, null, null);
		new DataImportRunner(properties, new DataImportService(properties, imports, reader, importer, Clock.systemUTC())).run(null);

		assertThat(imports.findAll()).anySatisfy(i -> {
			assertThat(i.getVersion()).isEqualTo("v-inexistente");
			assertThat(i.getStatus()).isEqualTo(ImportStatus.FAILED);
		});
		assertThat(imports.findFirstByStatusOrderByImportedAtDesc(ImportStatus.COMPLETED))
				.hasValueSatisfying(i -> assertThat(i.getVersion()).isNotEqualTo("v-inexistente"));
	}
}
