package br.com.graduaai.controller.admin;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.config.AuthenticatedUser;
import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.dto.AcademicTermDatesRequest;
import br.com.graduaai.dto.AcademicTermRequest;
import br.com.graduaai.dto.AcademicTermResponse;
import br.com.graduaai.dto.AdminCatalogResponse;
import br.com.graduaai.dto.AdminDashboardResponse;
import br.com.graduaai.dto.AdminRolesRequest;
import br.com.graduaai.dto.AdminUserResponse;
import br.com.graduaai.dto.AdminUserUpdateRequest;
import br.com.graduaai.dto.AuditEntryResponse;
import br.com.graduaai.dto.DataImportRequest;
import br.com.graduaai.dto.DataImportResponse;
import br.com.graduaai.dto.PageResponse;
import br.com.graduaai.dto.TaskResponse;
import br.com.graduaai.dto.TaskRunResponse;
import br.com.graduaai.service.AdminService;
import br.com.graduaai.service.AuditService;
import br.com.graduaai.service.CalendarService;
import br.com.graduaai.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Admin", description = "Operação do sistema: usuários, catálogo, calendário e auditoria")
@RestController
@RequestMapping(ApiPaths.API + "/admin")
@RequiredArgsConstructor
public class AdminController {
	private final AdminService admin;
	private final CalendarService calendar;
	private final AuditService audit;
	private final TaskService tasks;

	// GET /api/v1/admin/dashboard
	@Operation(summary = "Contagens e versão do catálogo")
	@GetMapping("/dashboard")
	public AdminDashboardResponse dashboard() {
		return admin.dashboard();
	}

	// GET /api/v1/admin/users?q=ana&page=0
	@Operation(summary = "Contas, com busca por nome ou e-mail")
	@GetMapping("/users")
	@PreAuthorize("hasAuthority('users:read')")
	public PageResponse<AdminUserResponse> users(@RequestParam(required = false) String q,
			@RequestParam(defaultValue = "0") int page) {
		return admin.users(q, PageRequest.of(page, 20, Sort.by(Sort.Direction.DESC, "createdAt")));
	}

	// PUT /api/v1/admin/users/0193f0c2-7a1b-7c3d-9e4f-5a6b7c8d9e0f/roles
	@Operation(summary = "Dá ou tira o papel de admin (derruba as sessões da pessoa)")
	@PutMapping("/users/{publicId}/roles")
	@PreAuthorize("hasAuthority('users:manage')")
	public AdminUserResponse roles(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@RequestBody AdminRolesRequest body) {
		return admin.setAdmin(me.getUserId(), publicId, body.admin());
	}

	// PATCH /api/v1/admin/users/0193f0c2-7a1b-7c3d-9e4f-5a6b7c8d9e0f
	@Operation(summary = "Ativa ou bloqueia a conta")
	@PatchMapping("/users/{publicId}")
	@PreAuthorize("hasAuthority('users:manage')")
	public AdminUserResponse update(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@Valid @RequestBody AdminUserUpdateRequest body) {
		return admin.setEnabled(me.getUserId(), publicId, body.enabled());
	}

	// GET /api/v1/admin/tasks
	@Operation(summary = "Tarefas manuais, com quantos itens cada uma afetaria agora")
	@GetMapping("/tasks")
	@PreAuthorize("hasAuthority('tasks:run')")
	public List<TaskResponse> tasks() {
		return tasks.list();
	}

	// POST /api/v1/admin/tasks/purge-drafts
	@Operation(summary = "Apaga os rascunhos de plano parados há mais de 30 dias")
	@PostMapping("/tasks/purge-drafts")
	@PreAuthorize("hasAuthority('tasks:run')")
	public TaskRunResponse purgeDrafts(@AuthenticationPrincipal AuthenticatedUser me) {
		return tasks.purgeDrafts(me.getUserId());
	}

	// POST /api/v1/admin/tasks/purge-accounts
	@Operation(summary = "Apaga de vez as contas arquivadas há mais de 30 dias, com tudo delas")
	@PostMapping("/tasks/purge-accounts")
	@PreAuthorize("hasAuthority('tasks:run')")
	public TaskRunResponse purgeAccounts(@AuthenticationPrincipal AuthenticatedUser me) {
		return tasks.purgeAccounts(me.getUserId());
	}

	// GET /api/v1/admin/imports
	@Operation(summary = "Importações do catálogo, da mais recente")
	@GetMapping("/imports")
	public List<DataImportResponse> imports() {
		return admin.imports();
	}

	// POST /api/v1/admin/imports
	@Operation(summary = "Importa uma versão do dados-curriculares (tag ou commit)")
	@PostMapping("/imports")
	@PreAuthorize("hasAuthority('catalog:import')")
	public DataImportResponse importVersion(@AuthenticationPrincipal AuthenticatedUser me,
			@Valid @RequestBody DataImportRequest body) {
		return admin.importVersion(me.getUserId(), body.version());
	}

	// GET /api/v1/admin/catalog
	@Operation(summary = "Cursos e estruturas, com o que saiu do catálogo")
	@GetMapping("/catalog")
	public AdminCatalogResponse catalog() {
		return admin.catalog();
	}

	// GET /api/v1/admin/calendar?institution=ufc
	@Operation(summary = "Períodos letivos de uma instituição")
	@GetMapping("/calendar")
	public List<AcademicTermResponse> calendar(@RequestParam String institution) {
		return calendar.list(institution);
	}

	// POST /api/v1/admin/calendar
	@Operation(summary = "Cadastra um período letivo")
	@PostMapping("/calendar")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasAuthority('calendar:manage')")
	public AcademicTermResponse createTerm(@AuthenticationPrincipal AuthenticatedUser me,
			@Valid @RequestBody AcademicTermRequest body) {
		return calendar.create(me.getUserId(), body);
	}

	// PUT /api/v1/admin/calendar/1
	@Operation(summary = "Muda as datas de um período letivo")
	@PutMapping("/calendar/{id}")
	@PreAuthorize("hasAuthority('calendar:manage')")
	public AcademicTermResponse updateTerm(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable Long id,
			@Valid @RequestBody AcademicTermDatesRequest body) {
		return calendar.reschedule(me.getUserId(), id, body.startsOn(), body.endsOn());
	}

	// DELETE /api/v1/admin/calendar/1
	@Operation(summary = "Apaga um período letivo")
	@DeleteMapping("/calendar/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasAuthority('calendar:manage')")
	public void deleteTerm(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable Long id) {
		calendar.delete(me.getUserId(), id);
	}

	// GET /api/v1/admin/audit?page=0
	@Operation(summary = "Auditoria, da mais recente")
	@GetMapping("/audit")
	@PreAuthorize("hasAuthority('audit:read')")
	public PageResponse<AuditEntryResponse> audit(@RequestParam(defaultValue = "0") int page) {
		return PageResponse.from(audit.list(PageRequest.of(page, 50)), e -> new AuditEntryResponse(e.getId(),
				e.getUserEmail(), e.getAction(), e.getTarget(), e.getDetails(), e.getCreatedAt()));
	}
}
