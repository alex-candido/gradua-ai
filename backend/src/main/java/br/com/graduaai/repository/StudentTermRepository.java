package br.com.graduaai.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import br.com.graduaai.model.StudentTerm;
import br.com.graduaai.model.Enrollment;

public interface StudentTermRepository extends JpaRepository<StudentTerm, Long> {
	List<StudentTerm> findByEnrollmentOrderByTerm(Enrollment enrollment);

	// Apaga em lote para o banco levar as tentativas junto (ON DELETE CASCADE).
	@Modifying(flushAutomatically = true)
	@Query("delete from StudentTerm t where t.enrollment = :enrollment")
	void deleteByEnrollment(Enrollment enrollment);

	@Modifying(flushAutomatically = true)
	@Query("delete from StudentTerm t where t.enrollment = :enrollment and t.id not in :kept")
	void deleteByEnrollmentExcept(Enrollment enrollment, Collection<Long> kept);
}
