package br.com.graduaai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.Student;
import br.com.graduaai.model.User;

public interface StudentRepository extends JpaRepository<Student, Long> {
	Optional<Student> findByUser(User user);
}
