package br.com.graduaai.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.AcademicTermRequest;
import br.com.graduaai.dto.AcademicTermResponse;
import br.com.graduaai.exception.BusinessException;
import br.com.graduaai.exception.NotFoundException;
import br.com.graduaai.model.AcademicTerm;
import br.com.graduaai.model.Institution;
import br.com.graduaai.repository.AcademicTermRepository;
import br.com.graduaai.repository.InstitutionRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CalendarService {
	private final AcademicTermRepository terms;
	private final InstitutionRepository institutions;
	private final AuditService audit;

	@Transactional(readOnly = true)
	public List<AcademicTermResponse> list(String institution) {
		return terms.findByInstitutionOrderByCodeDesc(institution(institution)).stream()
				.map(CalendarService::toResponse).toList();
	}

	@Transactional
	public AcademicTermResponse create(Long actorId, AcademicTermRequest request) {
		checkDates(request.startsOn(), request.endsOn());
		var institution = institution(request.institution());
		if (terms.findByInstitutionAndCode(institution, request.code()).isPresent()) {
			throw BusinessException.conflict("calendar.term.exists", request.code());
		}
		var term = terms.save(new AcademicTerm(institution, request.code(), request.startsOn(), request.endsOn()));
		audit.record(actorId, "calendar.create", label(term), dates(term));
		return toResponse(term);
	}

	@Transactional
	public AcademicTermResponse reschedule(Long actorId, Long id, LocalDate startsOn, LocalDate endsOn) {
		checkDates(startsOn, endsOn);
		var term = find(id);
		term.reschedule(startsOn, endsOn);
		audit.record(actorId, "calendar.update", label(term), dates(term));
		return toResponse(term);
	}

	@Transactional
	public void delete(Long actorId, Long id) {
		var term = find(id);
		terms.delete(term);
		audit.record(actorId, "calendar.delete", label(term), dates(term));
	}

	private Institution institution(String slug) {
		return institutions.findBySlug(slug).orElseThrow(() -> new NotFoundException("institution.not-found", slug));
	}

	private AcademicTerm find(Long id) {
		return terms.findById(id).orElseThrow(() -> new NotFoundException("calendar.term.not-found"));
	}

	private static void checkDates(LocalDate startsOn, LocalDate endsOn) {
		if (!endsOn.isAfter(startsOn)) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "calendar.term.dates");
		}
	}

	private static String label(AcademicTerm term) {
		return term.getInstitution().getSlug() + " " + term.getCode();
	}

	private static Map<String, Object> dates(AcademicTerm term) {
		return Map.of("startsOn", term.getStartsOn().toString(), "endsOn", term.getEndsOn().toString());
	}

	private static AcademicTermResponse toResponse(AcademicTerm term) {
		return new AcademicTermResponse(term.getId(), term.getInstitution().getSlug(), term.getCode(),
				term.getStartsOn(), term.getEndsOn());
	}
}
