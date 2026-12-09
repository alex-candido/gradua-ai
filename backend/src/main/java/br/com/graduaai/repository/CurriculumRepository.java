package br.com.graduaai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.graduaai.model.Curriculum;

public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {
	@Query("""
			select c from Curriculum c
			where concat(c.course.campus.institution.slug, '-', c.course.campus.slug, '-', c.course.slug, '-',
				replace(c.code, '.', '-')) = :slug""")
	Optional<Curriculum> findByPublicSlug(String slug);
}
