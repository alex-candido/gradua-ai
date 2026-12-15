package br.com.graduaai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.ClassSlot;
import br.com.graduaai.model.Institution;

public interface ClassSlotRepository extends JpaRepository<ClassSlot, Long> {
	List<ClassSlot> findByInstitutionOrderByShiftAscSlotAsc(Institution institution);

	boolean existsByInstitution(Institution institution);
}
