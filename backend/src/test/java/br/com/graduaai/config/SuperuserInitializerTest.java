package br.com.graduaai.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.model.Role;
import br.com.graduaai.repository.RoleRepository;
import br.com.graduaai.repository.UserRepository;
import br.com.graduaai.service.AuditService;

@SpringBootTest(properties = { "gradua.superuser.email=Super@Gradua.test", "gradua.superuser.password=senha-super-1" })
@Import(TestcontainersConfiguration.class)
class SuperuserInitializerTest {
	@Autowired
	SuperuserInitializer initializer;
	@Autowired
	UserRepository users;
	@Autowired
	RoleRepository roles;
	@Autowired
	PasswordEncoder passwordEncoder;
	@Autowired
	AuditService audit;

	@Test
	void shouldCreateTheSuperuserOnceAtStartup() {
		initializer.run(new DefaultApplicationArguments());
		var superuser = users.findByEmailIgnoreCase("super@gradua.test").orElseThrow();
		assertThat(superuser.hasRole(Role.SUPERUSER)).isTrue();
		assertThat(superuser.isEmailVerified()).isTrue();
		assertThat(passwordEncoder.matches("senha-super-1", superuser.getPasswordHash())).isTrue();
		assertThat(users.findAll()).filteredOn(u -> u.hasRole(Role.SUPERUSER)).hasSize(1);
	}

	@Test
	void shouldRecordAuditEntriesWithTheEmailOfTheMoment() {
		var superuser = users.findByEmailIgnoreCase("super@gradua.test").orElseThrow();
		audit.record(superuser.getId(), "users.grant-admin", "ana@exemplo.com", Map.of("role", Role.ADMIN));
		var entry = audit.list(PageRequest.of(0, 1)).getContent().getFirst();
		assertThat(entry.getUserEmail()).isEqualTo("super@gradua.test");
		assertThat(entry.getDetails()).containsEntry("role", Role.ADMIN);
	}
}
