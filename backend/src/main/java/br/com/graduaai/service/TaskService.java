package br.com.graduaai.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.TaskResponse;
import br.com.graduaai.dto.TaskRunResponse;
import br.com.graduaai.model.EnrollmentStatus;
import br.com.graduaai.model.User;
import br.com.graduaai.repository.EnrollmentRepository;
import br.com.graduaai.repository.UserRepository;
import lombok.RequiredArgsConstructor;

// Tarefas que o admin roda por botão; o produto não tem rotina agendada (spec A3, seção 6.1).
@Service
@Transactional
@RequiredArgsConstructor
public class TaskService {
	static final String PURGE_DRAFTS = "purge-drafts";
	static final String PURGE_ACCOUNTS = "purge-accounts";
	static final int DRAFT_IDLE_DAYS = 30;

	private final EnrollmentRepository enrollments;
	private final UserRepository users;
	private final FindByIndexNameSessionRepository<? extends Session> sessions;
	private final AuditService audit;
	private final Clock clock;

	@Transactional(readOnly = true)
	public List<TaskResponse> list() {
		return List.of(
				new TaskResponse(PURGE_DRAFTS, enrollments.countByStatusAndUpdatedAtBefore(EnrollmentStatus.DRAFT, draftCutoff())),
				new TaskResponse(PURGE_ACCOUNTS, users.countByArchivedAtBefore(accountCutoff())));
	}

	public TaskRunResponse purgeDrafts(Long actorId) {
		long deleted = enrollments.deleteByStatusAndUpdatedAtBefore(EnrollmentStatus.DRAFT, draftCutoff());
		audit.record(actorId, "tasks." + PURGE_DRAFTS, null, Map.of("deleted", deleted, "olderThanDays", DRAFT_IDLE_DAYS));
		return new TaskRunResponse(PURGE_DRAFTS, deleted);
	}

	public TaskRunResponse purgeAccounts(Long actorId) {
		var cutoff = accountCutoff();
		users.findByArchivedAtBefore(cutoff).forEach(user ->
				sessions.findByPrincipalName(user.getEmail()).keySet().forEach(sessions::deleteById));
		long deleted = users.deleteArchivedBefore(cutoff);
		audit.record(actorId, "tasks." + PURGE_ACCOUNTS, null, Map.of("deleted", deleted, "olderThanDays", User.ARCHIVE_DAYS));
		return new TaskRunResponse(PURGE_ACCOUNTS, deleted);
	}

	private Instant accountCutoff() {
		return clock.instant().minus(Duration.ofDays(User.ARCHIVE_DAYS));
	}

	private Instant draftCutoff() {
		return clock.instant().minus(Duration.ofDays(DRAFT_IDLE_DAYS));
	}
}
