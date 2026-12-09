package br.com.graduaai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.CurricularComponent;

public interface CurricularComponentRepository extends JpaRepository<CurricularComponent, Long> {
	long countByRemovedAtIsNotNull();
}
