package br.com.graduaai.model;

import br.com.graduaai.model.support.HourGroup;
import br.com.graduaai.model.support.Transcript;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(CurricularComponent.DISCIPLINE)
public class Discipline extends CurricularComponent {
	protected Discipline() {
	}

	public Discipline(String code, String name, int workloadHours) {
		super(code, name, workloadHours);
	}

	@Override
	public int completedHours(Transcript transcript) {
		boolean passed = transcript.hasPassed(code)
				|| (hasEquivalences() && equivalence().isSatisfiedBy(transcript));
		return passed ? workloadHours : 0;
	}

	@Override
	public HourGroup hourGroup(Nature nature) {
		return nature == Nature.MANDATORY ? HourGroup.MANDATORY : HourGroup.ELECTIVE;
	}

	@Override
	public boolean isScheduledInTerms() {
		return true;
	}

	@Override
	public String kindLabel() {
		return "Disciplina";
	}
}
