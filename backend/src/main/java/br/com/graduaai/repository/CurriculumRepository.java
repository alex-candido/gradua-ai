package br.com.graduaai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.Curriculum;

public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {
	Optional<Curriculum> findByCourse_SlugAndCode(String course, String code);

	Optional<Curriculum> findFirstByCourse_SlugAndCurrentTrueAndRemovedAtIsNull(String course);
}
