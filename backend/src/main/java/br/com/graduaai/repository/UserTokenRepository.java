package br.com.graduaai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.UserToken;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
	Optional<UserToken> findByTokenHash(String tokenHash);
}
