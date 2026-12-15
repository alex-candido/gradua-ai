package br.com.graduaai.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.graduaai.dto.ComponentView;
import br.com.graduaai.dto.PlanResult;
import br.com.graduaai.dto.PlannedTerm;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.Track;
import br.com.graduaai.model.support.HourGroup;
import br.com.graduaai.model.support.Transcript;
import br.com.graduaai.service.support.PlanOptions;
import br.com.graduaai.service.support.StudyPriority;
import br.com.graduaai.service.support.TermPlanner;

@Service
public class StudyPlanService {
	static final int MAX_TERMS = 20;

	public PlanResult plan(Curriculum curriculum, Transcript transcript, Optional<Track> track, PlanOptions options) {
		var priority = new StudyPriority(track);
		var planner = new TermPlanner(
				scheduledInTerms(curriculum, transcript, priority).stream()
						.filter(item -> !options.isDropped(item.getComponent().getCode()))
						.toList(),
				transcript,
				options,
				missingElectiveHours(curriculum, transcript));

		var terms = new ArrayList<PlannedTerm>();
		while (terms.size() < MAX_TERMS) {
			var chosen = planner.nextTerm();
			if (chosen.isEmpty()) {
				break;
			}
			terms.add(PlannedTerm.of(terms.size() + 1, views(chosen, priority)));
		}

		return new PlanResult(
				options.maxHoursPerTerm(),
				terms,
				alongTheWay(curriculum, transcript),
				unplanned(planner.remaining(), transcript),
				planner.missingElectiveHours());
	}

	static List<CurriculumComponent> scheduledInTerms(Curriculum curriculum, Transcript transcript,
			StudyPriority priority) {
		return curriculum.pendingFor(transcript).stream()
				.filter(item -> item.getComponent().isScheduledInTerms())
				.sorted(priority)
				.toList();
	}

	private static List<ComponentView> alongTheWay(Curriculum curriculum, Transcript transcript) {
		return curriculum.pendingFor(transcript).stream()
				.filter(item -> !item.getComponent().isScheduledInTerms())
				.map(item -> ComponentView.of(item, false, List.of()))
				.toList();
	}

	private static int missingElectiveHours(Curriculum curriculum, Transcript transcript) {
		int done = curriculum.getComponents().stream()
				.filter(item -> item.hourGroup() == HourGroup.ELECTIVE)
				.mapToInt(item -> item.getComponent().completedHours(transcript))
				.sum();
		return Math.max(0, curriculum.getLimits().electiveMinHours() - done);
	}

	private static List<ComponentView> unplanned(List<CurriculumComponent> remaining, Transcript transcript) {
		return remaining.stream()
				.filter(CurriculumComponent::isMandatory)
				.map(item -> ComponentView.of(item, false, item.prerequisite().missingFor(transcript)))
				.toList();
	}

	private static List<ComponentView> views(List<CurriculumComponent> items, StudyPriority priority) {
		return items.stream().map(item -> ComponentView.of(item, priority.inTrack(item), List.of())).toList();
	}
}
