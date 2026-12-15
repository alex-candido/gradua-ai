package br.com.graduaai.service;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.DeleteAccountRequest;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.Enrollment;
import br.com.graduaai.model.PlanKind;
import br.com.graduaai.model.Role;
import br.com.graduaai.model.User;
import br.com.graduaai.repository.AttemptRepository;
import br.com.graduaai.repository.EnrollmentRepository;
import br.com.graduaai.repository.PlanAdjustmentRepository;
import br.com.graduaai.repository.PlanRepository;
import br.com.graduaai.repository.StudentRepository;
import br.com.graduaai.repository.StudentTermRepository;
import br.com.graduaai.repository.UserConsentRepository;
import br.com.graduaai.repository.UserIdentityRepository;
import br.com.graduaai.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountDataService {
	static final String DELETE_WORD = "EXCLUIR";

	private final UserRepository users;
	private final UserIdentityRepository identities;
	private final UserConsentRepository consents;
	private final StudentRepository students;
	private final EnrollmentRepository enrollments;
	private final StudentTermRepository studentTerms;
	private final AttemptRepository attempts;
	private final PlanRepository plans;
	private final PlanAdjustmentRepository adjustments;
	private final AuditService audit;
	private final PasswordEncoder passwordEncoder;
	private final FindByIndexNameSessionRepository<? extends Session> sessions;
	private final Clock clock;

	// Sem hash de senha, tokens nem sessões: só o que a pessoa informou e o que o app guardou dela.
	@Transactional(readOnly = true)
	public Map<String, Object> export(Long userId) {
		var user = find(userId);
		var data = new LinkedHashMap<String, Object>();
		data.put("account", map(
				"name", user.getName(),
				"email", user.getEmail(),
				"emailVerifiedAt", user.getEmailVerifiedAt(),
				"createdAt", user.getCreatedAt(),
				"lastLoginAt", user.getLastLoginAt(),
				"logins", identities.findByUser(user).stream().map(i -> i.getProvider().getLabel()).toList()));
		data.put("consents", consents.findByUserOrderByAcceptedAt(user).stream()
				.map(c -> map("document", c.getDocument().getLabel(), "version", c.getVersion(),
						"acceptedAt", c.getAcceptedAt(), "ip", c.getIpAddress() == null ? null : c.getIpAddress().getHostAddress()))
				.toList());
		data.put("courses", students.findByUser(user)
				.map(student -> enrollments.findByStudentOrderByCreatedAt(student).stream().map(this::course).toList())
				.orElse(List.of()));
		return data;
	}

	@Transactional
	public void delete(Long userId, DeleteAccountRequest request) {
		var user = find(userId);
		if (user.getRoles().stream().anyMatch(role -> role.getName().equals(Role.SUPERUSER))) {
			throw new BusinessException(HttpStatus.FORBIDDEN, "account.delete.superuser");
		}
		boolean confirmed = user.hasPassword()
				? request.password() != null && passwordEncoder.matches(request.password(), user.getPasswordHash())
				: DELETE_WORD.equals(request.confirmation());
		if (!confirmed) {
			throw new BusinessException(HttpStatus.FORBIDDEN,
					user.hasPassword() ? "account.delete.password" : "account.delete.confirmation");
		}
		user.archive(clock.instant());
		audit.record(userId, "account.archived", null, Map.of());
		sessions.findByPrincipalName(user.getEmail()).keySet().forEach(sessions::deleteById);
	}

	@Transactional
	public void restore(Long userId) {
		var user = find(userId);
		if (user.isArchived()) {
			user.restore();
			audit.record(userId, "account.restored", null, Map.of());
		}
	}

	private Map<String, Object> course(Enrollment enrollment) {
		var curriculum = enrollment.getCurriculum();
		var course = curriculum.getCourse();
		var byTerm = new LinkedHashMap<String, List<Map<String, Object>>>();
		attempts.findByStudentTermEnrollment(enrollment).forEach(a -> byTerm
				.computeIfAbsent(a.getStudentTerm().getTerm(), t -> new ArrayList<>())
				.add(map("code", a.getComponent().getCode(), "name", a.getComponent().getName(),
						"result", a.getResult() == null ? null : a.getResult().getLabel(),
						"hours", a.getHours(), "source", a.getSource().getLabel())));
		var terms = studentTerms.findByEnrollmentOrderByTerm(enrollment).stream()
				.map(t -> map("term", t.getTerm(), "status", t.getStatus().getLabel(),
						"components", byTerm.getOrDefault(t.getTerm(), List.of())))
				.toList();
		var plan = plans.findByEnrollmentAndKind(enrollment, PlanKind.MAIN).map(p -> map(
				"id", p.getPublicId(),
				"track", p.getTrack() == null ? null : p.getTrack().getName(),
				"maxHoursPerTerm", p.getMaxHoursPerTerm(),
				"maxComponentsPerTerm", p.getMaxComponentsPerTerm(),
				"adjustments", adjustments.findByPlan(p).stream()
						.map(a -> map("code", a.getComponent().getCode(), "kind", a.getKind().getLabel(), "term", a.getTerm()))
						.toList()))
				.orElse(null);
		return map(
				"institution", course.getCampus().getInstitution().getAcronym(),
				"course", course.getName(),
				"curriculum", curriculum.getCode(),
				"entryTerm", enrollment.getEntryTerm(),
				"status", enrollment.getStatus().getLabel(),
				"closedAt", enrollment.getClosedAt(),
				"terms", terms,
				"plan", plan);
	}

	private User find(Long userId) {
		return users.findById(userId).orElseThrow(() -> new NotFoundException("user.not-found"));
	}

	private static Map<String, Object> map(Object... pairs) {
		var map = new LinkedHashMap<String, Object>();
		for (int i = 0; i < pairs.length; i += 2) {
			map.put((String) pairs[i], pairs[i + 1]);
		}
		return map;
	}
}
