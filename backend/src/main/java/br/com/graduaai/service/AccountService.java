package br.com.graduaai.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.ChangePasswordRequest;
import br.com.graduaai.dto.MeResponse;
import br.com.graduaai.dto.UpdateProfileRequest;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.Role;
import br.com.graduaai.model.User;
import br.com.graduaai.repository.UserIdentityRepository;
import br.com.graduaai.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {
	private final UserRepository users;
	private final UserIdentityRepository identities;
	private final PasswordEncoder passwordEncoder;
	private final ConsentService consentService;

	@Transactional(readOnly = true)
	public MeResponse getMe(Long userId) {
		return toMe(find(userId));
	}

	@Transactional
	public MeResponse updateProfile(Long userId, UpdateProfileRequest request) {
		var user = find(userId);
		if (request.name() != null) {
			user.setName(request.name().trim());
		}
		return toMe(user);
	}

	@Transactional
	public void recordLogin(Long userId) {
		find(userId).setLastLoginAt(java.time.Instant.now());
	}

	@Transactional
	public void changePassword(Long userId, ChangePasswordRequest request) {
		var user = find(userId);
		if (!user.hasPassword()) {
			throw new BusinessException("account.password.not-set");
		}
		if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
			throw new BusinessException("account.password.current-incorrect");
		}
		user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
	}

	@Transactional
	public MeResponse acceptConsents(Long userId, String remoteAddress) {
		var user = find(userId);
		consentService.acceptCurrent(user, remoteAddress);
		return toMe(user);
	}

	private User find(Long userId) {
		return users.findById(userId).orElseThrow(() -> new NotFoundException("user.not-found"));
	}

	private MeResponse toMe(User user) {
		var loginMethods = new ArrayList<String>();
		if (user.hasPassword()) {
			loginMethods.add("PASSWORD");
		}
		identities.findByUser(user).forEach(i -> loginMethods.add(i.getProvider().name()));
		var authorities = AppUserDetailsService.authoritiesOf(user).stream()
				.map(GrantedAuthority::getAuthority).sorted().toList();
		return new MeResponse(user.getPublicId(), user.getName(), user.getEmail(), user.isEmailVerified(),
				user.hasPassword(), loginMethods, roleNames(user), authorities,
				consentService.isRequired(user), user.deletesAt());
	}

	private static List<String> roleNames(User user) {
		return user.getRoles().stream().map(Role::getName).sorted(Comparator.naturalOrder()).toList();
	}
}
