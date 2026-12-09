package br.com.graduaai.model;

import java.time.Instant;

import br.com.graduaai.model.support.Removable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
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
@Table(name = "campuses")
@Getter
public class Campus extends BaseEntity implements Removable {
	@Setter
	@Column(name = "removed_at")
	private Instant removedAt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "institution_id", nullable = false, updatable = false)
	private Institution institution;

	@Column(nullable = false)
	private String slug;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String city;

	@Column(nullable = false, length = 2)
	private String state;

	@Column(nullable = false, length = 2)
	private String country;

	@OneToMany(mappedBy = "campus", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("name")
	private List<Course> courses = new ArrayList<>();

	protected Campus() {
	}

	Campus(Institution institution, String slug, String name, String city, String state, String country) {
		this.institution = institution;
		this.slug = slug;
		this.name = name;
		this.city = city;
		this.state = state;
		this.country = country;
	}

	public Course addCourse(
			String slug,
			String name,
			String icon,
			String color,
			Degree degree,
			Modality modality,
			Shift shift) {
		var course = new Course(this, slug, name, icon, color, degree, modality, shift);
		courses.add(course);
		return course;
	}

	public List<Course> getCourses() { return Collections.unmodifiableList(courses); }

	public void update(String name, String city, String state, String country) {
		this.name = name;
		this.city = city;
		this.state = state;
		this.country = country;
	}
}
