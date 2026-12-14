package br.com.graduaai.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.TaskResponse;
import br.com.graduaai.dto.TaskRunResponse;
import br.com.graduaai.model.EnrollmentStatus;
import br.com.graduaai.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;

// Tarefas que o admin roda por botão; o produto não tem rotina agendada (spec A3, seção 6.1).
@Service
@Transactional
@RequiredArgsConstructor
public class TaskService {
	static final String PURGE_DRAFTS = "purge-drafts";
	static final int DRAFT_IDLE_DAYS = 30;

	private final EnrollmentRepository enrollments;
	private final AuditService audit;
	private final Clock clock;

	@Transactional(readOnly = true)
	public List<TaskResponse> list() {
		return List.of(new TaskResponse(PURGE_DRAFTS,
				enrollments.countByStatusAndUpdatedAtBefore(EnrollmentStatus.DRAFT, draftCutoff())));
	}

	public TaskRunResponse purgeDrafts(Long actorId) {
		long deleted = enrollments.deleteByStatusAndUpdatedAtBefore(EnrollmentStatus.DRAFT, draftCutoff());
		audit.record(actorId, "tasks." + PURGE_DRAFTS, null, Map.of("deleted", deleted, "olderThanDays", DRAFT_IDLE_DAYS));
		return new TaskRunResponse(PURGE_DRAFTS, deleted);
	}

	private Instant draftCutoff() {
		return clock.instant().minus(Duration.ofDays(DRAFT_IDLE_DAYS));
	}
}
