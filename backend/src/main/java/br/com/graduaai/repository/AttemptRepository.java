package br.com.graduaai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.Attempt;
import br.com.graduaai.model.Enrollment;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
	List<Attempt> findByStudentTermEnrollment(Enrollment enrollment);
}
