package br.com.graduaai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.DataImport;
import br.com.graduaai.model.ImportStatus;

public interface DataImportRepository extends JpaRepository<DataImport, Long> {
	Optional<DataImport> findFirstByStatusOrderByImportedAtDesc(ImportStatus status);
}
