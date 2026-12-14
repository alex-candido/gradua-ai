package br.com.graduaai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.ConsentDocument;
import br.com.graduaai.model.User;
import br.com.graduaai.model.UserConsent;

public interface UserConsentRepository extends JpaRepository<UserConsent, Long> {
	boolean existsByUserAndDocumentAndVersion(User user, ConsentDocument document, String version);
}
