package br.com.graduaai.service.support;

import java.util.Comparator;
import java.util.Optional;

import br.com.graduaai.model.CurriculumComponent;
import br.com.graduaai.model.Track;

public record StudyPriority(Optional<Track> track) implements Comparator<CurriculumComponent> {
	private static final Comparator<CurriculumComponent> BY_TERM = Comparator.comparing(
			item -> item.getSuggestedTerm() == null ? Integer.MAX_VALUE : item.getSuggestedTerm());

	@Override
	public int compare(CurriculumComponent first, CurriculumComponent second) {
		return Comparator.comparing((CurriculumComponent item) -> !item.isMandatory())
				.thenComparing(BY_TERM)
				.thenComparing(item -> !inTrack(item))
				.thenComparing(item -> item.getComponent().getName())
				.compare(first, second);
	}

	public boolean inTrack(CurriculumComponent item) {
		return track.map(t -> t.contains(item.getComponent())).orElse(false);
	}
}
