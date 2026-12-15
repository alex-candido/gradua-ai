package br.com.graduaai.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.graduaai.config.AuthenticatedUser;
import br.com.graduaai.controller.support.ApiPaths;
import br.com.graduaai.dto.AdjustmentRequest;
import br.com.graduaai.dto.HistoryRequest;
import br.com.graduaai.dto.PlanDetailResponse;
import br.com.graduaai.dto.PlanPreferencesRequest;
import br.com.graduaai.dto.PlanSummaryResponse;
import br.com.graduaai.dto.ScenarioRequest;
import br.com.graduaai.dto.ScenarioSummaryResponse;
import br.com.graduaai.dto.TermEnrollmentRequest;
import br.com.graduaai.dto.TermResultsRequest;
import br.com.graduaai.dto.TermResultsResponse;
import br.com.graduaai.dto.WeekCourseRequest;
import br.com.graduaai.dto.WeekRequest;
import br.com.graduaai.dto.WeekResponse;
import br.com.graduaai.service.CycleService;
import br.com.graduaai.service.WeekService;
import br.com.graduaai.service.PlanSaveService;
import br.com.graduaai.service.PlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Meus planos", description = "Cursos e planos do aluno logado")
@RestController
@RequestMapping(ApiPaths.API + "/me/plans")
@RequiredArgsConstructor
public class PlanController {
	private final PlanSaveService planSave;
	private final PlanService plans;
	private final CycleService cycle;
	private final WeekService week;

	// GET /api/v1/me/plans
	@Operation(summary = "Cursos ativos do aluno, com % feito e formatura prevista")
	@GetMapping
	public List<PlanSummaryResponse> list(@AuthenticationPrincipal AuthenticatedUser me) {
		return plans.list(me.getUserId());
	}

	// GET /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10
	@Operation(summary = "Um plano: as escolhas do aluno e o plano calculado")
	@GetMapping("/{publicId}")
	public PlanDetailResponse get(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId) {
		return plans.get(me.getUserId(), publicId);
	}

	// POST /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/scenarios  {"name":"E se eu trancar 2027.1"}
	@Operation(summary = "E se?: cria um cenário copiando o plano (preferências e ajustes), até 5 por curso")
	@PostMapping("/{publicId}/scenarios")
	@ResponseStatus(HttpStatus.CREATED)
	public PlanDetailResponse createScenario(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@Valid @RequestBody(required = false) ScenarioRequest body) {
		return plans.createScenario(me.getUserId(), publicId, body);
	}

	// DELETE /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10
	@Operation(summary = "Descarta um cenário com os ajustes dele (o plano principal não sai por aqui)")
	@DeleteMapping("/{publicId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void discard(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId) {
		plans.discardScenario(me.getUserId(), publicId);
	}

	// POST /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/adopt
	@Operation(summary = "O cenário vira o plano principal; o principal de antes vira o cenário \"Plano anterior (dd/mm)\"")
	@PostMapping("/{publicId}/adopt")
	public PlanDetailResponse adopt(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId) {
		return plans.adopt(me.getUserId(), publicId);
	}

	// GET /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/scenarios
	@Operation(summary = "Os cenários do curso do plano, com a formatura de cada um")
	@GetMapping("/{publicId}/scenarios")
	public List<ScenarioSummaryResponse> scenarios(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId) {
		return plans.scenarios(me.getUserId(), publicId);
	}

	// PATCH /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10  {"track":"ia","maxHours":320,"maxCourses":5}
	@Operation(summary = "Troca as preferências (trilha, carga, limite de cadeiras) e devolve o plano recalculado")
	@PatchMapping("/{publicId}")
	public PlanDetailResponse choose(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@Valid @RequestBody PlanPreferencesRequest body) {
		return plans.choose(me.getUserId(), publicId, body);
	}

	// PUT /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/adjustments/CK0211  {"kind":"defer","term":"2027.2"}
	@Operation(summary = "Fixa, adia ou tira uma cadeira do plano (substitui o ajuste anterior dela)")
	@PutMapping("/{publicId}/adjustments/{code}")
	public PlanDetailResponse adjust(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@PathVariable String code, @Valid @RequestBody AdjustmentRequest body) {
		return plans.adjust(me.getUserId(), publicId, code, body);
	}

	// PUT /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/terms/2027.1/enrollment  {"codes":["CK0211"]} ou {"skip":true}
	@Operation(summary = "Confirma ou corrige a matrícula do semestre atual, ou tranca o semestre")
	@PutMapping("/{publicId}/terms/{term}/enrollment")
	public PlanDetailResponse enroll(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@PathVariable String term, @RequestBody TermEnrollmentRequest body) {
		return cycle.enroll(me.getUserId(), publicId, term, body);
	}

	// PUT /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/terms/2027.1/results  {"results":{"CK0211":"passed"},"activityHours":{"AT0001":40}}
	@Operation(summary = "Registra ou corrige como foi o semestre e devolve a formatura antes e depois")
	@PutMapping("/{publicId}/terms/{term}/results")
	public TermResultsResponse results(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@PathVariable String term, @RequestBody TermResultsRequest body) {
		return cycle.results(me.getUserId(), publicId, term, body);
	}

	// GET /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/week
	@Operation(summary = "Minha semana: as aulas do semestre em curso, ou o que fazer antes dele")
	@GetMapping("/{publicId}/week")
	public WeekResponse week(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId) {
		return week.week(me.getUserId(), publicId);
	}

	// PUT /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/week/CK0211  {"teacher":"Ana","meetings":[{"weekday":1,"startsAt":"08:00","endsAt":"10:00","room":"Bloco 910"}]}
	@Operation(summary = "Troca as aulas e o professor de uma cadeira do semestre em curso")
	@PutMapping("/{publicId}/week/{code}")
	public WeekResponse saveWeekCourse(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@PathVariable String code, @RequestBody WeekCourseRequest body) {
		return week.save(me.getUserId(), publicId, code, body);
	}

	// PUT /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/week  {"courses":[{"code":"CK0211","meetings":[…]}]}
	@Operation(summary = "Vários horários de uma vez; casa só as cadeiras do semestre em curso")
	@PutMapping("/{publicId}/week")
	public WeekResponse saveWeek(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@RequestBody WeekRequest body) {
		return week.saveAll(me.getUserId(), publicId, body);
	}

	// GET /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/week.ics
	@Operation(summary = "As aulas do semestre em curso para a agenda (.ics), toda semana até o fim do semestre")
	@GetMapping(value = "/{publicId}/week.ics", produces = "text/calendar")
	public ResponseEntity<String> weekCalendar(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId) {
		var calendar = week.calendar(me.getUserId(), publicId);
		return ResponseEntity.ok()
				.contentType(new MediaType("text", "calendar", StandardCharsets.UTF_8))
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"gradua-" + calendar.term() + ".ics\"")
				.body(calendar.body());
	}

	// DELETE /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/adjustments/CK0211
	@Operation(summary = "Desfaz o ajuste da cadeira")
	@DeleteMapping("/{publicId}/adjustments/{code}")
	public PlanDetailResponse undo(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@PathVariable String code) {
		return plans.undo(me.getUserId(), publicId, code);
	}

	// PUT /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/history  {"done":["CK0211"],"activityHours":{"AT0001":40}}
	@Operation(summary = "Troca o histórico do curso (cadeiras feitas e horas de atividades) e devolve o plano recalculado")
	@PutMapping("/{publicId}/history")
	public PlanDetailResponse history(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId,
			@Valid @RequestBody HistoryRequest body) {
		planSave.replaceHistory(me.getUserId(), publicId, body);
		return plans.get(me.getUserId(), publicId);
	}

	// POST /api/v1/me/plans/0193c8f0-7c1e-7a3b-9f00-2b6c1d4e5a10/close
	@Operation(summary = "Encerra o curso deste plano")
	@PostMapping("/{publicId}/close")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void close(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable UUID publicId) {
		planSave.close(me.getUserId(), publicId);
	}
}
