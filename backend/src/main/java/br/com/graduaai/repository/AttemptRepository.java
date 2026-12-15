package br.com.graduaai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.Attempt;
import br.com.graduaai.model.AttemptSource;
import br.com.graduaai.model.Enrollment;
import br.com.graduaai.model.StudentTerm;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
	List<Attempt> findByStudentTermEnrollment(Enrollment enrollment);

	List<Attempt> findByStudentTerm(StudentTerm studentTerm);

	boolean existsByStudentTermAndSource(StudentTerm studentTerm, AttemptSource source);
}
