package br.com.graduaai.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByEmailIgnoreCase(String email);

	Optional<User> findByPublicId(UUID publicId);

	boolean existsByEmailIgnoreCase(String email);
}
