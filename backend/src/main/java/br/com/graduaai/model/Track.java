package br.com.graduaai.model;

import java.time.Instant;

import br.com.graduaai.model.support.Removable;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tracks")
@Getter
public class Track extends BaseEntity implements Removable {
	@Setter
	@Column(name = "removed_at")
	private Instant removedAt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "curriculum_id", nullable = false, updatable = false)
	private Curriculum curriculum;

	@Column(nullable = false)
	private String slug;

	@Column(nullable = false)
	private String name;

	private String description;

	@ManyToMany
	@JoinTable(name = "track_components",
			joinColumns = @JoinColumn(name = "track_id"),
			inverseJoinColumns = @JoinColumn(name = "component_id"))
	private Set<CurricularComponent> components = new LinkedHashSet<>();

	protected Track() {
	}

	Track(Curriculum curriculum, String slug, String name, String description) {
		this.curriculum = curriculum;
		this.slug = slug;
		this.name = name;
		this.description = description;
	}

	public void add(CurricularComponent component) {
		components.add(component);
	}

	public boolean contains(CurricularComponent component) {
		return components.contains(component);
	}

	public Set<CurricularComponent> getComponents() { return Collections.unmodifiableSet(components); }

	public void update(String name, String description) {
		this.name = name;
		this.description = description;
	}

	public void clearComponents() {
		components.clear();
	}
}
