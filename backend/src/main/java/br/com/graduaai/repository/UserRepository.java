package br.com.graduaai.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import br.com.graduaai.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByEmailIgnoreCase(String email);

	Optional<User> findByPublicId(UUID publicId);

	boolean existsByIdAndArchivedAtIsNotNull(Long id);

	long countByArchivedAtBefore(Instant cutoff);

	List<User> findByArchivedAtBefore(Instant cutoff);

	// Apaga em lote para o banco levar junto aluno, cursos, planos, aceites e logins (ON DELETE CASCADE).
	@Modifying
	@Query("delete from User u where u.archivedAt < :cutoff")
	int deleteArchivedBefore(Instant cutoff);

	boolean existsByEmailIgnoreCase(String email);

	@Query("select u from User u where lower(u.email) like lower(concat('%', :q, '%')) or lower(u.name) like lower(concat('%', :q, '%'))")
	Page<User> search(String q, Pageable pageable);

	@Query("select count(u) from User u join u.roles r where r.name = :role")
	long countByRole(String role);
}
