package br.com.graduaai.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Embeddable
@Getter
@EqualsAndHashCode
public class Prerequisite {
	@ManyToOne(optional = false)
	@JoinColumn(name = "prerequisite_id", nullable = false)
	private CurricularComponent prerequisite;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	@EqualsAndHashCode.Exclude
	private PrerequisiteSource source;

	protected Prerequisite() {
	}

	Prerequisite(CurricularComponent prerequisite, PrerequisiteSource source) {
		this.prerequisite = prerequisite;
		this.source = source;
	}
}
