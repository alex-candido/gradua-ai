package br.com.graduaai.model;

import java.time.Instant;

import br.com.graduaai.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "data_imports")
@Getter
public class DataImport extends BaseEntity {
	@Column(nullable = false, length = 80)
	private String version;

	@Column(name = "imported_at", nullable = false)
	private Instant importedAt;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private ImportStatus status;

	private String message;

	@Column(nullable = false)
	private int courses;

	@Column(nullable = false)
	private int components;

	protected DataImport() {
	}

	public DataImport(String version, Instant startedAt) {
		this.version = version;
		this.importedAt = startedAt;
		this.status = ImportStatus.PROCESSING;
	}

	public void complete(int courses, int components) {
		this.status = ImportStatus.COMPLETED;
		this.courses = courses;
		this.components = components;
	}

	public void fail(String message) {
		this.status = ImportStatus.FAILED;
		this.message = message;
	}
}
