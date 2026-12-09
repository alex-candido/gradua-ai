package br.com.graduaai.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.AuditEntry;

public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {
	Page<AuditEntry> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
