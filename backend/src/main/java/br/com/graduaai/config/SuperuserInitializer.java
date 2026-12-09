package br.com.graduaai.config;

import java.time.Instant;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.model.Role;
import br.com.graduaai.model.User;
import br.com.graduaai.repository.RoleRepository;
import br.com.graduaai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Order(0)
@RequiredArgsConstructor
public class SuperuserInitializer implements ApplicationRunner {
	private final GraduaProperties properties;
	private final UserRepository users;
	private final RoleRepository roles;
	private final PasswordEncoder passwordEncoder;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		var superuser = properties.superuser();
		if (superuser == null || !superuser.isEnabled() || users.existsByEmailIgnoreCase(superuser.email())) {
			return;
		}
		var user = new User(superuser.email(), "Superuser");
		user.setPasswordHash(passwordEncoder.encode(superuser.password()));
		user.setEmailVerifiedAt(Instant.now());
		user.grant(roles.findByName(Role.SUPERUSER).orElseThrow());
		users.save(user);
		log.info("Superuser {} criado", user.getEmail());
	}
}
