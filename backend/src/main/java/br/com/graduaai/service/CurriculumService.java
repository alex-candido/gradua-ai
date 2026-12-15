package br.com.graduaai.service;

import static br.com.graduaai.service.support.Text.value;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.dto.ComponentView;
import br.com.graduaai.dto.CurriculumDetail;
import br.com.graduaai.dto.PlanResult;
import br.com.graduaai.dto.PlanView;
import br.com.graduaai.dto.PlanView.Adjustment;
import br.com.graduaai.dto.PlanView.Completed;
import br.com.graduaai.dto.PlanView.PlanTerm;
import br.com.graduaai.dto.PlannedTerm;
import br.com.graduaai.dto.TranscriptCheck;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.Track;
import br.com.graduaai.model.support.Transcript;
import br.com.graduaai.repository.CurriculumRepository;
import br.com.graduaai.service.support.CoherenceAlerts;
import br.com.graduaai.service.support.PlanChange;
import br.com.graduaai.service.support.PlanChange.Kind;
import br.com.graduaai.service.support.PlanOptions;
import br.com.graduaai.service.support.Semester;
import br.com.graduaai.service.support.StudyPriority;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CurriculumService {
	private final CurriculumRepository curricula;
	private final ProgressService progress;
	private final AvailabilityService availability;
	private final StudyPlanService studyPlan;
	private final TermCalendar calendar;

	private Optional<Curriculum> find(String course, String curriculum) {
		return curriculum == null || curriculum.isBlank()
				? curricula.findFirstByCourse_SlugAndCurrentTrueAndRemovedAtIsNull(course)
				: curricula.findByCourse_SlugAndCode(course, curriculum);
	}

	public Optional<CurriculumDetail> detail(String course, String curriculum) {
		return find(course, curriculum).map(CurriculumDetail::of);
	}

	public Optional<TranscriptCheck> check(String course, String curriculum, List<String> done, Map<String, Integer> hours) {
		return find(course, curriculum).map(c -> check(c, done, hours));
	}

	public Optional<PlanView> plan(String course, String curriculum, List<String> done, Map<String, Integer> hours, String track,
			PlanOptions options) {
		return find(course, curriculum).map(c -> plan(c, done, hours, List.of(), track, options,
				calendar.current(c.getCourse().getInstitution()).term()));
	}

	private TranscriptCheck check(Curriculum curriculum, List<String> done, Map<String, Integer> hours) {
		var informed = Transcript.of(new HashSet<>(done), hours);
		var report = progress.calculate(curriculum, curriculum.resolve(informed), Optional.empty());
		return new TranscriptCheck(report, CoherenceAlerts.of(curriculum, informed));
	}

	// Em curso conta como feita para planejar (supõe aprovação), mas não entra no progresso (spec B1, seção 4).
	public PlanView plan(Curriculum curriculum, List<String> done, Map<String, Integer> hours, List<String> ongoing,
			String trackSlug, PlanOptions requested, Semester start) {
		var track = Optional.ofNullable(trackSlug).flatMap(curriculum::findTrack);
		var limits = curriculum.getLimits();
		var options = requested.within(limits);
		var informed = curriculum.resolve(Transcript.of(new HashSet<>(done), hours));
		var planned = new HashSet<>(done);
		planned.addAll(ongoing);
		var transcript = ongoing.isEmpty() ? informed : curriculum.resolve(Transcript.of(planned, hours));

		var plan = studyPlan.plan(curriculum, transcript, track, options);
		var report = availability.check(curriculum, transcript, track);
		var scheduled = StudyPlanService.scheduledInTerms(curriculum, transcript, new StudyPriority(track));

		var terms = plan.terms().stream()
				.map(term -> new PlanTerm(
						term.number(),
						start.labelOf(term.number()),
						term.hours(),
						term.components(),
						addable(scheduled, transcript, plan.terms(), term, options)))
				.toList();

		var changes = Stream.concat(
				PlanChange.parseAll(Kind.SKIP, options.deferred()),
				PlanChange.parseAll(Kind.ADD, options.added()));
		var adjustments = changes
				.map(change -> {
					var without = studyPlan.plan(curriculum, transcript, track, options.without(change.raw()));
					return adjustment(change, plan, without, start);
				})
				.toList();

		var completed = curriculum.getComponents().stream()
				.filter(item -> item.getComponent().completedHours(informed) > 0)
				.map(item -> Completed.of(item, informed, done))
				.toList();

		return new PlanView(
				progress.calculate(curriculum, informed, track),
				track.map(Track::getSlug).orElse(null),
				options.maxHoursPerTerm(),
				options.maxComponentsPerTerm(),
				sorted(options.deferred()),
				sorted(options.added()),
				limits.minHoursPerTerm(),
				limits.maxHoursPerTerm(),
				terms,
				plan.alongTheWay(),
				plan.unplanned(),
				plan.missingElectiveHours(),
				report.available(),
				report.blocked(),
				completed,
				adjustments,
				graduation(start, plan));
	}

	private static List<String> addable(List<CurriculumComponent> scheduled, Transcript transcript,
			List<PlannedTerm> terms, PlannedTerm term, PlanOptions options) {
		var before = transcript.withPassed(codesUntil(terms, term.number() - 1));
		var upToHere = codesUntil(terms, term.number());

		return scheduled.stream()
				.filter(item -> item.prerequisite().isSatisfiedBy(before))
				.map(CurriculumComponent::getComponent)
				.filter(c -> !upToHere.contains(c.getCode()))
				.filter(c -> !options.isDropped(c.getCode()))
				.filter(c -> !options.isDeferred(c.getCode(), term.number()))
				.filter(c -> term.hours() + c.getWorkloadHours() <= options.maxHoursWithAdded())
				.map(c -> c.getCode())
				.toList();
	}

	private static Adjustment adjustment(PlanChange change, PlanResult plan, PlanResult without, Semester start) {
		var now = positions(plan);
		var before = positions(without);
		var applied = change.kind() == Kind.ADD ? now : before;

		var moved = Stream.concat(now.keySet().stream(), before.keySet().stream())
				.filter(code -> !code.equals(change.code()))
				.filter(code -> !Objects.equals(now.get(code), before.get(code)))
				.distinct()
				.sorted()
				.toList();

		return new Adjustment(
				value(change.kind()),
				change.code(),
				change.term(),
				start.labelOf(change.term()),
				Objects.equals(applied.get(change.code()), change.term()),
				moved,
				graduation(start, without));
	}

	private static String graduation(Semester start, PlanResult plan) {
		return plan.terms().isEmpty() ? null : start.labelOf(plan.terms().size());
	}

	private static Map<String, Integer> positions(PlanResult plan) {
		var positions = new HashMap<String, Integer>();
		plan.terms().forEach(t -> t.components().forEach(c -> positions.put(c.code(), t.number())));
		return positions;
	}

	private static List<String> codesUntil(List<PlannedTerm> terms, int last) {
		return terms.stream().filter(t -> t.number() <= last)
				.flatMap(t -> t.components().stream()).map(ComponentView::code).toList();
	}

	private static List<String> sorted(Set<String> values) {
		return values.stream().sorted().toList();
	}
}
