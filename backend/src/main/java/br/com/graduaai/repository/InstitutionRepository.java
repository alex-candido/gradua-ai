package br.com.graduaai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.Institution;

public interface InstitutionRepository extends JpaRepository<Institution, Long> {
	Optional<Institution> findBySlug(String slug);
}
