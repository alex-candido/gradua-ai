package br.com.graduaai.service;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.AuditEntry;
import br.com.graduaai.repository.AuditEntryRepository;
import br.com.graduaai.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditService {
	private final AuditEntryRepository entries;
	private final UserRepository users;

	@Transactional
	public void record(Long userId, String action, String target, Map<String, Object> details) {
		var user = users.findById(userId).orElseThrow(() -> new NotFoundException("user.not-found"));
		entries.save(new AuditEntry(user, action, target, details));
	}

	@Transactional(readOnly = true)
	public Page<AuditEntry> list(Pageable pageable) {
		return entries.findAllByOrderByCreatedAtDesc(pageable);
	}
}
