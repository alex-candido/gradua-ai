package br.com.graduaai.model;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "privileges")
@Getter
public class Privilege extends BaseEntity {
	@Column(nullable = false, unique = true)
	private String name;

	protected Privilege() {
	}
}
