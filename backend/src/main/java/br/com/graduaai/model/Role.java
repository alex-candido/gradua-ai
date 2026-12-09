package br.com.graduaai.model;

import java.util.LinkedHashSet;
import java.util.Set;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "roles")
@Getter
public class Role extends BaseEntity {
	public static final String STUDENT = "ROLE_STUDENT";
	public static final String ADMIN = "ROLE_ADMIN";
	public static final String SUPERUSER = "ROLE_SUPERUSER";

	@Column(nullable = false, unique = true)
	private String name;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "roles_privileges",
			joinColumns = @JoinColumn(name = "role_id"),
			inverseJoinColumns = @JoinColumn(name = "privilege_id"))
	private Set<Privilege> privileges = new LinkedHashSet<>();

	protected Role() {
	}
}
