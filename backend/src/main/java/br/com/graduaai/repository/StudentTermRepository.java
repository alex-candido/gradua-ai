package br.com.graduaai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.StudentTerm;
import br.com.graduaai.model.Enrollment;

public interface StudentTermRepository extends JpaRepository<StudentTerm, Long> {
	List<StudentTerm> findByEnrollmentOrderByTerm(Enrollment enrollment);
}
