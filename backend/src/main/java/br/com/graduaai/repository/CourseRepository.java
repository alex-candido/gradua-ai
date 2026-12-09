package br.com.graduaai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
