package br.com.graduaai.service;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.model.ConsentDocument;
import br.com.graduaai.model.User;
import br.com.graduaai.model.UserConsent;
import br.com.graduaai.repository.UserConsentRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConsentService {
	// Data dos textos publicados em /transparency/terms e /transparency/privacy; muda junto com eles.
	public static final String CURRENT_VERSION = "2026-12-13";
	private static final Pattern IP_LITERAL = Pattern.compile("[0-9A-Fa-f:.]{2,45}");

	private final UserConsentRepository consents;

	@Transactional
	public void acceptCurrent(User user, String remoteAddress) {
		var ip = parseIp(remoteAddress);
		Arrays.stream(ConsentDocument.values())
				.filter(d -> !consents.existsByUserAndDocumentAndVersion(user, d, CURRENT_VERSION))
				.forEach(d -> consents.save(new UserConsent(user, d, CURRENT_VERSION, ip)));
	}

	@Transactional(readOnly = true)
	public boolean isRequired(User user) {
		return Arrays.stream(ConsentDocument.values())
				.anyMatch(d -> !consents.existsByUserAndDocumentAndVersion(user, d, CURRENT_VERSION));
	}

	// Só aceita IP literal, para o InetAddress nunca consultar o DNS.
	static InetAddress parseIp(String value) {
		if (value == null || !IP_LITERAL.matcher(value).matches()) return null;
		try {
			return InetAddress.getByName(value);
		} catch (UnknownHostException e) {
			return null;
		}
	}
}
