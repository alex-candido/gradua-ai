package br.com.graduaai.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.IdentityProvider;
import br.com.graduaai.model.UserIdentity;

public interface UserIdentityRepository extends JpaRepository<UserIdentity, Long> {
	Optional<UserIdentity> findByProviderAndProviderUserId(IdentityProvider provider, String providerUserId);
}
