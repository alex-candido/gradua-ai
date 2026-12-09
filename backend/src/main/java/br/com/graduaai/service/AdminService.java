package br.com.graduaai.service;

import java.util.Comparator;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.AdminCatalogResponse;
import br.com.graduaai.dto.AdminCourseResponse;
import br.com.graduaai.dto.AdminDashboardResponse;
import br.com.graduaai.dto.AdminUserResponse;
import br.com.graduaai.dto.CatalogVersionResponse;
import br.com.graduaai.dto.DataImportResponse;
import br.com.graduaai.dto.PageResponse;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.DataImport;
import br.com.graduaai.model.Role;
import br.com.graduaai.model.User;
import br.com.graduaai.repository.CourseRepository;
import br.com.graduaai.repository.CurricularComponentRepository;
import br.com.graduaai.repository.DataImportRepository;
import br.com.graduaai.repository.RoleRepository;
import br.com.graduaai.repository.StudentRepository;
import br.com.graduaai.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {
	private final UserRepository users;
	private final RoleRepository roles;
	private final StudentRepository students;
	private final CourseRepository courses;
	private final CurricularComponentRepository components;
	private final DataImportRepository imports;
	private final DataImportService dataImports;
	private final AuditService audit;
	private final FindByIndexNameSessionRepository<? extends Session> sessions;

	@Transactional(readOnly = true)
	public CatalogVersionResponse catalogVersion() {
		return dataImports.current()
				.map(i -> new CatalogVersionResponse(i.getVersion(), i.getImportedAt(), i.getCourses(), i.getComponents()))
				.orElse(null);
	}

	@Transactional(readOnly = true)
	public AdminDashboardResponse dashboard() {
		return new AdminDashboardResponse(users.count(), students.count(), users.countByRole(Role.ADMIN),
				courses.countByRemovedAtIsNull(), catalogVersion());
	}

	@Transactional(readOnly = true)
	public PageResponse<AdminUserResponse> users(String q, Pageable pageable) {
		return PageResponse.from(users.search(q == null ? "" : q.trim(), pageable), AdminService::toUser);
	}

	@Transactional
	public AdminUserResponse setAdmin(Long actorId, UUID publicId, boolean admin) {
		var user = target(actorId, publicId);
		var role = roles.findByName(Role.ADMIN).orElseThrow();
		if (admin == user.hasRole(Role.ADMIN)) {
			return toUser(user);
		}
		if (admin) {
			user.grant(role);
		} else {
			user.revoke(role);
		}
		endSessions(user);
		audit.record(actorId, admin ? "users.grant-admin" : "users.revoke-admin", user.getEmail(), null);
		return toUser(user);
	}

	@Transactional
	public AdminUserResponse setEnabled(Long actorId, UUID publicId, boolean enabled) {
		var user = target(actorId, publicId);
		if (enabled == user.isEnabled()) {
			return toUser(user);
		}
		user.setEnabled(enabled);
		if (!enabled) {
			endSessions(user);
		}
		audit.record(actorId, enabled ? "users.enable" : "users.disable", user.getEmail(), null);
		return toUser(user);
	}

	public DataImportResponse importVersion(Long actorId, String version) {
		var result = dataImports.importVersion(version);
		audit.record(actorId, "catalog.import", version, Map.of("status", result.getStatus().name()));
		return toImport(result);
	}

	@Transactional(readOnly = true)
	public java.util.List<DataImportResponse> imports() {
		return imports.findTop50ByOrderByImportedAtDesc().stream().map(AdminService::toImport).toList();
	}

	@Transactional(readOnly = true)
	public AdminCatalogResponse catalog() {
		var list = courses.findAllWithCampus().stream().map(c -> new AdminCourseResponse(c.getPublicSlug(), c.getName(),
				c.getCampus().getInstitution().getAcronym(), c.getCampus().getName(), c.getRemovedAt(),
				c.getCurricula().stream().sorted(Comparator.comparing(cu -> cu.getCode()))
						.map(cu -> new AdminCourseResponse.Curriculum(cu.getCode(), cu.isCurrent(), cu.getRemovedAt()))
						.toList()))
				.toList();
		return new AdminCatalogResponse(catalogVersion(), components.countByRemovedAtIsNotNull(), list);
	}

	private User target(Long actorId, UUID publicId) {
		var user = users.findByPublicId(publicId).orElseThrow(() -> new NotFoundException("user.not-found"));
		if (user.getId().equals(actorId) || user.hasRole(Role.SUPERUSER)) {
			throw new BusinessException(HttpStatus.FORBIDDEN, "admin.user.protected");
		}
		return user;
	}

	private void endSessions(User user) {
		sessions.findByPrincipalName(user.getEmail()).keySet().forEach(sessions::deleteById);
	}

	private static AdminUserResponse toUser(User user) {
		return new AdminUserResponse(user.getPublicId(), user.getName(), user.getEmail(), user.isEnabled(),
				user.isEmailVerified(), user.getRoles().stream().map(Role::getName).sorted().toList(),
				user.getCreatedAt(), user.getLastLoginAt());
	}

	private static DataImportResponse toImport(DataImport i) {
		return new DataImportResponse(i.getId(), i.getVersion(), i.getImportedAt(), i.getStatus().name(), i.getMessage(),
				i.getCourses(), i.getComponents());
	}
}
