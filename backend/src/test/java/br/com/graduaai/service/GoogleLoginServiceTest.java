package br.com.graduaai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.TestcontainersConfiguration;
import br.com.graduaai.dto.RegisterRequest;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.model.Role;
import br.com.graduaai.repository.StudentRepository;
import br.com.graduaai.repository.UserRepository;
import br.com.graduaai.service.GoogleLoginService.GoogleProfile;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class GoogleLoginServiceTest {
	@Autowired
	GoogleLoginService google;
	@Autowired
	AuthService authService;
	@Autowired
	UserRepository users;
	@Autowired
	StudentRepository students;

	@Test
	void shouldCreateAConfirmedStudentOnFirstLoginAndFindItAgain() {
		var profile = profile(uniqueEmail());
		var userId = google.loginOrRegister(profile);
		var user = users.findById(userId).orElseThrow();
		assertThat(user.isEmailVerified()).isTrue();
		assertThat(user.hasPassword()).isFalse();
		assertThat(user.hasRole(Role.STUDENT)).isTrue();
		assertThat(students.findByUser(user)).isPresent();
		assertThat(google.loginOrRegister(profile)).isEqualTo(userId);
	}

	@Test
	void shouldLinkAConfirmedAccountKeepingThePassword() {
		var email = uniqueEmail();
		var user = authService.register(new RegisterRequest("Ana", email, "senha-forte-1", true), "127.0.0.1");
		user.setEmailVerifiedAt(java.time.Instant.now());
		assertThat(google.loginOrRegister(profile(email.toUpperCase()))).isEqualTo(user.getId());
		assertThat(user.hasPassword()).isTrue();
	}

	@Test
	void shouldDropThePasswordOfAnUnconfirmedAccountWhenLinking() {
		var email = uniqueEmail();
		var user = authService.register(new RegisterRequest("Ana", email, "senha-forte-1", true), "127.0.0.1");
		google.loginOrRegister(profile(email));
		assertThat(user.hasPassword()).isFalse();
		assertThat(user.isEmailVerified()).isTrue();
	}

	@Test
	void shouldRejectAnEmailGoogleDidNotVerify() {
		assertThatThrownBy(() -> google.loginOrRegister(new GoogleProfile("x", uniqueEmail(), false, "Ana")))
				.isInstanceOf(BusinessException.class);
	}

	private static GoogleProfile profile(String email) {
		return new GoogleProfile(UUID.randomUUID().toString(), email, true, "Ana Google");
	}

	private static String uniqueEmail() {
		return "aluno-" + UUID.randomUUID() + "@exemplo.com";
	}
}
