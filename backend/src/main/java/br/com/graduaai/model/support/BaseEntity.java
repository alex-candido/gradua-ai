package br.com.graduaai.model.support;

import org.hibernate.Hibernate;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

@MappedSuperclass
@Getter
public abstract class BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Override
	public final boolean equals(Object other) {
		if (this == other) return true;
		if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) return false;
		return id != null && id.equals(((BaseEntity) other).getId());
	}

	@Override
	public final int hashCode() {
		return Hibernate.getClass(this).hashCode();
	}
}
