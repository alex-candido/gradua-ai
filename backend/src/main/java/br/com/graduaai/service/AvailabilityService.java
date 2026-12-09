package br.com.graduaai.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.graduaai.dto.AvailabilityReport;
import br.com.graduaai.dto.ComponentView;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.Track;
import br.com.graduaai.model.support.Transcript;
import br.com.graduaai.service.support.ComponentNames;
import br.com.graduaai.service.support.StudyPriority;

@Service
public class AvailabilityService {
	public AvailabilityReport check(Curriculum curriculum, Transcript transcript, Optional<Track> track) {
		var priority = new StudyPriority(track);
		var names = ComponentNames.of(curriculum);
		List<ComponentView> available = new ArrayList<>();
		List<ComponentView> blocked = new ArrayList<>();

		for (var item : curriculum.pendingFor(transcript).stream().sorted(priority).toList()) {
			var missing = names.namesOf(item.prerequisite().missingFor(transcript));
			var view = ComponentView.of(item, priority.inTrack(item), missing);
			(missing.isEmpty() ? available : blocked).add(view);
		}
		return new AvailabilityReport(available, blocked);
	}
}
