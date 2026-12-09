package br.com.graduaai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.AcademicTerm;
import br.com.graduaai.model.Institution;

public interface AcademicTermRepository extends JpaRepository<AcademicTerm, Long> {
	Optional<AcademicTerm> findByInstitutionAndCode(Institution institution, String code);
}
