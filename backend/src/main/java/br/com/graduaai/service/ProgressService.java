package br.com.graduaai.service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.graduaai.dto.ProgressBar;
import br.com.graduaai.dto.ProgressReport;
import br.com.graduaai.dto.TrackProgress;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.Track;
import br.com.graduaai.model.support.HourGroup;
import br.com.graduaai.model.support.Transcript;

@Service
public class ProgressService {
	public ProgressReport calculate(Curriculum curriculum, Transcript transcript, Optional<Track> track) {
		var done = completedHoursByGroup(curriculum, transcript);
		var limits = curriculum.getLimits();
		var groups = List.of(
				bar(HourGroup.MANDATORY, done, limits.mandatoryHours()),
				bar(HourGroup.ELECTIVE, done, limits.electiveMinHours()),
				bar(HourGroup.ACTIVITY, done, limits.activityHours()));
		int counted = groups.stream().mapToInt(ProgressBar::countedHours).sum();
		var total = new ProgressBar("Total", counted, limits.totalMinHours());
		return new ProgressReport(total, groups, track.map(t -> trackProgress(t, transcript)).orElse(null));
	}

	private static Map<HourGroup, Integer> completedHoursByGroup(Curriculum curriculum, Transcript transcript) {
		Map<HourGroup, Integer> done = new EnumMap<>(HourGroup.class);
		for (var item : curriculum.getComponents()) {
			done.merge(item.hourGroup(), item.getComponent().completedHours(transcript), Integer::sum);
		}
		return done;
	}

	private static ProgressBar bar(HourGroup group, Map<HourGroup, Integer> done, int required) {
		return new ProgressBar(group.getLabel(), done.getOrDefault(group, 0), required);
	}

	private static TrackProgress trackProgress(Track track, Transcript transcript) {
		int completed = (int) track.getComponents().stream().filter(c -> c.isCompletedBy(transcript)).count();
		return new TrackProgress(track.getSlug(), track.getName(), completed, track.getComponents().size());
	}
}
