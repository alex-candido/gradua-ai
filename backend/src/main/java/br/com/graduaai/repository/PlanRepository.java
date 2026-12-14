package br.com.graduaai.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.Enrollment;
import br.com.graduaai.model.Plan;
import br.com.graduaai.model.PlanKind;

public interface PlanRepository extends JpaRepository<Plan, Long> {
	Optional<Plan> findByPublicId(UUID publicId);

	Optional<Plan> findByEnrollmentAndKind(Enrollment enrollment, PlanKind kind);
}
