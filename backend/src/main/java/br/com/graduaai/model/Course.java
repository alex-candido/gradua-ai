package br.com.graduaai.model;

import java.time.Instant;

import br.com.graduaai.model.support.Removable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "courses")
@Getter
public class Course extends BaseEntity implements Removable {
	@Setter
	@Column(name = "removed_at")
	private Instant removedAt;

	public static final String DEFAULT_ICON = "graduation-cap";

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "campus_id", nullable = false, updatable = false)
	private Campus campus;

	@Column(nullable = false)
	private String slug;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String icon = DEFAULT_ICON;

	private String color;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private Degree degree;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private Modality modality;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private Shift shift;

	@OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("code DESC")
	private List<Curriculum> curricula = new ArrayList<>();

	protected Course() {
	}

	Course(
			Campus campus,
			String slug,
			String name,
			String icon,
			String color,
			Degree degree,
			Modality modality,
			Shift shift) {
		this.campus = campus;
		this.slug = slug;
		this.name = name;
		this.icon = icon == null || icon.isBlank() ? DEFAULT_ICON : icon;
		this.color = color;
		this.degree = degree;
		this.modality = modality;
		this.shift = shift;
	}

	public Curriculum addCurriculum(
			String code,
			Curriculum.HourLimits limits,
			int minSemesters,
			int maxSemesters,
			int standardSemesters) {
		var curriculum = new Curriculum(this, code, limits, minSemesters, maxSemesters, standardSemesters);
		curricula.add(curriculum);
		return curriculum;
	}

	public Optional<Curriculum> currentCurriculum() {
		return curricula.stream().filter(Curriculum::isCurrent).findFirst();
	}

	public String getPublicSlug() {
		return slug;
	}

	public Institution getInstitution() { return campus.getInstitution(); }
	public List<Curriculum> getCurricula() { return Collections.unmodifiableList(curricula); }

	public void update(String name, String icon, String color, Degree degree, Modality modality, Shift shift) {
		this.name = name;
		this.icon = icon;
		this.color = color;
		this.degree = degree;
		this.modality = modality;
		this.shift = shift;
	}
}
