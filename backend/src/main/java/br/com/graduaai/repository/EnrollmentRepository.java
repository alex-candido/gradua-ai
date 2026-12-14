package br.com.graduaai.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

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

	List<Enrollment> findByStudentOrderByCreatedAt(Student student);
}
