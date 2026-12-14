package br.com.graduaai.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.Enrollment;
import br.com.graduaai.model.EnrollmentStatus;
import br.com.graduaai.model.Student;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
	Optional<Enrollment> findByPublicId(UUID publicId);

	List<Enrollment> findByStudentAndStatusOrderByCreatedAtDesc(Student student, EnrollmentStatus status);

	Optional<Enrollment> findByStudentAndCurriculumAndStatus(Student student, Curriculum curriculum, EnrollmentStatus status);

	long countByStudentAndStatus(Student student, EnrollmentStatus status);

	long countByStatusAndDraftTokenHashAndCreatedAtAfter(EnrollmentStatus status, String draftTokenHash, Instant after);

	long countByStatusAndStudentAndCreatedAtAfter(EnrollmentStatus status, Student student, Instant after);

	long countByStatusAndUpdatedAtBefore(EnrollmentStatus status, Instant before);

	// Apaga direto no banco; semestres, tentativas e planos saem pela cascata das FKs.
	@Modifying
	@Query("DELETE FROM Enrollment e WHERE e.status = :status AND e.updatedAt < :before")
	int deleteByStatusAndUpdatedAtBefore(EnrollmentStatus status, Instant before);

	List<Enrollment> findByStudentOrderByCreatedAt(Student student);
}
