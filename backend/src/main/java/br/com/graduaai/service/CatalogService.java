package br.com.graduaai.service;

import static br.com.graduaai.service.support.Text.blankToNull;
import static br.com.graduaai.service.support.Text.plain;
import static br.com.graduaai.service.support.Text.value;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.CourseSummary;
import br.com.graduaai.dto.InstitutionDetail;
import br.com.graduaai.dto.InstitutionSummary;
import br.com.graduaai.model.Course;
import br.com.graduaai.model.Institution;
import br.com.graduaai.repository.ClassSlotRepository;
import br.com.graduaai.repository.CourseRepository;
import br.com.graduaai.repository.InstitutionRepository;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CatalogService {
	private final InstitutionRepository institutions;
	private final CourseRepository courses;
	private final ClassSlotRepository classSlots;

	public List<CourseSummary> searchCourses(String q) {
		var query = blankToNull(q);
		return courses.findAllAvailable().stream()
				.filter(c -> query == null || plain(c.getName() + " " + c.getInstitution().getAcronym() + " "
						+ c.getCampus().getName()).contains(plain(query)))
				.sorted(Comparator.comparing(Course::getName, String.CASE_INSENSITIVE_ORDER))
				.limit(20)
				.map(CourseSummary::of).toList();
	}

	public List<InstitutionSummary> search(String q, String category, String uf) {
		String query = blankToNull(q), cat = blankToNull(category), state = blankToNull(uf);
		return institutions.findAll().stream()
				.filter(i -> query == null || plain(i.getAcronym() + " " + i.getName() + " " + i.getCity())
						.contains(plain(query)))
				.filter(i -> cat == null || value(i.getCategory()).equals(cat))
				.filter(i -> state == null || i.getState().equalsIgnoreCase(state))
				.sorted(Comparator.comparing(Institution::getCategory)
						.thenComparing(Institution::getAcronym, String.CASE_INSENSITIVE_ORDER))
				.map(InstitutionSummary::of).toList();
	}

	public Optional<InstitutionDetail> find(String slug) {
		return institutions.findBySlug(slug)
				.map(i -> InstitutionDetail.of(i, classSlots.findByInstitutionOrderByShiftAscSlotAsc(i)));
	}
}
