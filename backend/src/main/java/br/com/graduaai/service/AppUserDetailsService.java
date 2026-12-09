package br.com.graduaai.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.config.AppUserDetails;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.User;
import br.com.graduaai.repository.UserRepository;
@Service
public class AppUserDetailsService implements UserDetailsService {

	private final UserRepository users;

	public AppUserDetailsService(UserRepository users) {
		this.users = users;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String email) {
		var user = users.findByEmailIgnoreCase(email.trim())
				.filter(User::hasPassword)
				.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

		return new AppUserDetails(user.getId(), user.getEmail(), user.getPasswordHash(), user.isEnabled(),
				authoritiesOf(user));
	}

	@Transactional(readOnly = true)
	public Set<GrantedAuthority> authoritiesFor(Long userId) {
		return authoritiesOf(users.findById(userId).orElseThrow(() -> new NotFoundException("user.not-found")));
	}

	public static Set<GrantedAuthority> authoritiesOf(User user) {
		var authorities = new HashSet<GrantedAuthority>();
		user.getRoles().forEach(role -> {
			authorities.add(new SimpleGrantedAuthority(role.getName()));
			role.getPrivileges().forEach(p -> authorities.add(new SimpleGrantedAuthority(p.getName())));
		});
		return authorities;
	}
}
