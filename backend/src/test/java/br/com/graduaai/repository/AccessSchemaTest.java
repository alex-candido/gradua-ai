package br.com.graduaai.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.model.Role;
import br.com.graduaai.model.User;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class AccessSchemaTest {
	@Autowired
	JdbcTemplate jdbc;
	@Autowired
	UserRepository users;
	@Autowired
	RoleRepository roles;

	@Test
	void shouldRejectTheSameEmailWithDifferentCase() {
		users.saveAndFlush(new User("Ana@Exemplo.com", "Ana"));
		assertThatThrownBy(() -> jdbc.update("INSERT INTO users (public_id, email, name, created_at, updated_at) "
				+ "VALUES (gen_random_uuid(), 'ANA@exemplo.com', 'Outra', now(), now())"))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldOnlyAcceptRoleNamesStartingWithRole() {
		assertThatThrownBy(() -> jdbc.update("INSERT INTO roles (name) VALUES ('ADMIN')"))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldSeedThreeRolesWithTheirPrivileges() {
		assertThat(roles.findByName(Role.STUDENT).orElseThrow().getPrivileges()).isEmpty();
		assertThat(roles.findByName(Role.ADMIN).orElseThrow().getPrivileges()).extracting("name")
				.containsExactlyInAnyOrder("catalog:import", "calendar:manage", "users:read", "tasks:run");
		assertThat(roles.findByName(Role.SUPERUSER).orElseThrow().getPrivileges()).hasSize(6);
	}

	@Test
	void shouldGiveEachUserAPublicIdAndTimestamps() {
		var user = users.saveAndFlush(new User("bia@exemplo.com", "Bia"));
		assertThat(user.getPublicId()).isNotNull();
		assertThat(user.getCreatedAt()).isNotNull();
	}
}
