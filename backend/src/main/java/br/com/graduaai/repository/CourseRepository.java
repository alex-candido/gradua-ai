package br.com.graduaai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.graduaai.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
	@Query("select c from Course c join fetch c.campus p join fetch p.institution where c.removedAt is null")
	List<Course> findAllAvailable();

	@Query("select c from Course c join fetch c.campus p join fetch p.institution order by p.institution.slug, c.name")
	List<Course> findAllWithCampus();

	long countByRemovedAtIsNull();

}
