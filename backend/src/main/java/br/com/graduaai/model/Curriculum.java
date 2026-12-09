package br.com.graduaai.model;

import java.time.Instant;

import br.com.graduaai.model.support.Removable;

import br.com.graduaai.model.support.Transcript;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "curricula")
@Getter
public class Curriculum extends BaseEntity implements Removable {
	@Setter
	@Column(name = "removed_at")
	private Instant removedAt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "course_id", nullable = false, updatable = false)
	private Course course;

	@Column(nullable = false)
	private String code;

	@Column(nullable = false)
	private boolean current;

	@Embedded
	private HourLimits limits;

	@Column(nullable = false)
	private int minSemesters;

	@Column(nullable = false)
	private int maxSemesters;

	@Column(nullable = false)
	private int standardSemesters;

	@OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("id")
	private List<CurriculumComponent> components = new ArrayList<>();

	@OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Track> tracks = new ArrayList<>();

	protected Curriculum() {
	}

	Curriculum(Course course, String code, HourLimits limits, int minSemesters, int maxSemesters,
			int standardSemesters) {
		this.course = course;
		this.code = code;
		this.limits = limits;
		this.minSemesters = minSemesters;
		this.maxSemesters = maxSemesters;
		this.standardSemesters = standardSemesters;
	}

	public CurriculumComponent include(CurricularComponent component, Nature nature, Integer suggestedTerm) {
		var entry = new CurriculumComponent(this, component, nature, suggestedTerm);
		components.add(entry);
		return entry;
	}

	public Track addTrack(String slug, String name, String description) {
		var track = new Track(this, slug, name, description);
		tracks.add(track);
		return track;
	}

	public Optional<Track> findTrack(String slug) {
		return tracks.stream().filter(track -> track.getSlug().equals(slug)).findFirst();
	}

	public Transcript resolve(Transcript transcript) {
		var completed = components.stream()
				.map(CurriculumComponent::getComponent)
				.filter(component -> component.isCompletedBy(transcript))
				.map(CurricularComponent::getCode)
				.toList();
		return transcript.withPassed(completed);
	}

	public List<CurriculumComponent> pendingFor(Transcript transcript) {
		return components.stream().filter(item -> !item.getComponent().isCompletedBy(transcript)).toList();
	}

	public void markAsCurrent() {
		this.current = true;
	}

	public String getPublicSlug() {
		return course.getPublicSlug() + "-" + code.replace('.', '-');
	}

	public HourLimits getLimits() {
		if (limits.minHoursPerTerm() != null && limits.maxHoursPerTerm() != null) {
			return limits;
		}
		// nem todo relatório traz a carga por semestre; o semestre sugerido mais pesado serve de teto
		var heaviestTerm = components.stream()
				.filter(item -> item.getSuggestedTerm() != null)
				.collect(Collectors.groupingBy(CurriculumComponent::getSuggestedTerm,
						Collectors.summingInt(item -> item.getComponent().getWorkloadHours())))
				.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		return new HourLimits(limits.totalMinHours(), limits.mandatoryHours(), limits.electiveMinHours(),
				limits.activityHours(),
				limits.minHoursPerTerm() != null ? limits.minHoursPerTerm() : 0,
				limits.maxHoursPerTerm() != null ? limits.maxHoursPerTerm() : heaviestTerm);
	}

	public List<CurriculumComponent> getComponents() { return Collections.unmodifiableList(components); }
	public List<Track> getTracks() { return Collections.unmodifiableList(tracks); }

	@Embeddable
	public record HourLimits(
			@Column(name = "total_min_hours", nullable = false) int totalMinHours,
			@Column(name = "mandatory_hours", nullable = false) int mandatoryHours,
			@Column(name = "elective_min_hours", nullable = false) int electiveMinHours,
			@Column(name = "activity_hours", nullable = false) int activityHours,
			@Column(name = "min_hours_per_term") Integer minHoursPerTerm,
			@Column(name = "max_hours_per_term") Integer maxHoursPerTerm) {
	}

	public void update(HourLimits limits, int minSemesters, int maxSemesters, int standardSemesters, boolean current) {
		this.limits = limits;
		this.minSemesters = minSemesters;
		this.maxSemesters = maxSemesters;
		this.standardSemesters = standardSemesters;
		this.current = current;
	}

	public void clearComponents() {
		components.clear();
	}
}
