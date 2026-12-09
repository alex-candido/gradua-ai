package br.com.graduaai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.IdentityProvider;
import br.com.graduaai.model.User;
import br.com.graduaai.model.UserIdentity;

public interface UserIdentityRepository extends JpaRepository<UserIdentity, Long> {
	List<UserIdentity> findByUser(User user);

	Optional<UserIdentity> findByProviderAndProviderUserId(IdentityProvider provider, String providerUserId);
}
