package br.com.graduaai.model;

import br.com.graduaai.model.support.HourGroup;
import br.com.graduaai.model.support.Transcript;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;

@Entity
@DiscriminatorValue(CurricularComponent.ACTIVITY)
@Getter
public class Activity extends CurricularComponent {
	@Enumerated(EnumType.ORDINAL)
	@Column(name = "activity_type")
	private ActivityType type;

	protected Activity() {
	}

	public Activity(String code, String name, int workloadHours, ActivityType type) {
		super(code, name, workloadHours);
		this.type = type;
	}

	@Override
	public int completedHours(Transcript transcript) {
		return Math.min(transcript.hoursOf(code), workloadHours);
	}

	@Override
	public HourGroup hourGroup(Nature nature) {
		return HourGroup.ACTIVITY;
	}

	@Override
	public boolean isScheduledInTerms() {
		return type.isScheduledInTerms();
	}

	@Override
	public String kindLabel() {
		return type.getLabel();
	}

	public void changeType(ActivityType type) {
		this.type = type;
	}
}
