package br.com.graduaai.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.RegisterRequest;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.model.Role;
import br.com.graduaai.model.Student;
import br.com.graduaai.model.User;
import br.com.graduaai.repository.RoleRepository;
import br.com.graduaai.repository.StudentRepository;
import br.com.graduaai.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
	private final UserRepository users;
	private final RoleRepository roles;
	private final StudentRepository students;
	private final PasswordEncoder passwordEncoder;
	private final ConsentService consentService;

	@Transactional
	public User register(RegisterRequest request, String remoteAddress) {
		var user = newStudent(request.email(), request.name());
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		consentService.acceptCurrent(user, remoteAddress);
		return user;
	}

	@Transactional
	public User newStudent(String email, String name) {
		if (users.existsByEmailIgnoreCase(normalizeEmail(email))) {
			throw BusinessException.conflict("account.email-taken");
		}
		var user = new User(email, name);
		user.grant(roles.findByName(Role.STUDENT).orElseThrow());
		users.save(user);
		students.save(new Student(user));
		return user;
	}

	static String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
