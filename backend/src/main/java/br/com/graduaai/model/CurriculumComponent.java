package br.com.graduaai.model;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;
import java.util.Set;

import br.com.graduaai.model.support.BaseEntity;
import br.com.graduaai.model.support.HourGroup;
import br.com.graduaai.model.support.Requirement;
import br.com.graduaai.model.support.Transcript;
import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "curriculum_components")
@Getter
public class CurriculumComponent extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "curriculum_id", nullable = false, updatable = false)
	private Curriculum curriculum;

	@ManyToOne(optional = false)
	@JoinColumn(name = "component_id", nullable = false, updatable = false)
	private CurricularComponent component;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private Nature nature;

	@Column(name = "suggested_term")
	private Integer suggestedTerm;

	@ElementCollection
	@CollectionTable(name = "curriculum_component_prerequisites",
			joinColumns = @JoinColumn(name = "curriculum_component_id"))
	private Set<Prerequisite> prerequisiteLinks = new LinkedHashSet<>();

	protected CurriculumComponent() {
	}

	CurriculumComponent(Curriculum curriculum, CurricularComponent component, Nature nature, Integer suggestedTerm) {
		this.curriculum = curriculum;
		this.component = component;
		this.nature = nature;
		this.suggestedTerm = suggestedTerm;
	}

	public HourGroup hourGroup() {
		return component.hourGroup(nature);
	}

	public boolean isMandatory() {
		return nature == Nature.MANDATORY;
	}

	public Requirement prerequisite() {
		var prerequisites = getPrerequisites();
		return prerequisites.isEmpty() ? Requirement.none()
				: Requirement.allOf(prerequisites.stream().map(CurricularComponent::getCode).sorted().toList());
	}

	public void addPrerequisite(CurricularComponent prerequisite) {
		prerequisiteLinks.add(new Prerequisite(prerequisite, PrerequisiteSource.OFFICIAL));
	}

	public void addSuggestedPrerequisite(CurricularComponent prerequisite) {
		prerequisiteLinks.add(new Prerequisite(prerequisite, PrerequisiteSource.SUGGESTED));
	}

	public Set<CurricularComponent> getSuggestedPrerequisites() {
		return linked(PrerequisiteSource.SUGGESTED);
	}

	private Set<CurricularComponent> linked(PrerequisiteSource source) {
		return prerequisiteLinks.stream().filter(link -> link.getSource() == source)
				.map(Prerequisite::getPrerequisite)
				.sorted(Comparator.comparing(CurricularComponent::getCode))
				.collect(Collectors.toCollection(LinkedHashSet::new));
	}

	public boolean canBeTakenBy(Transcript transcript) {
		return !component.isCompletedBy(transcript) && prerequisite().isSatisfiedBy(transcript);
	}

	public Set<CurricularComponent> getPrerequisites() {
		return linked(PrerequisiteSource.OFFICIAL);
	}
}
