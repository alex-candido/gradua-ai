package br.com.graduaai.model.support;

import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

@MappedSuperclass
@Getter
public abstract class PublicEntity extends TimestampedEntity {
	@UuidGenerator(style = UuidGenerator.Style.VERSION_7)
	@Column(name = "public_id", nullable = false, updatable = false, unique = true)
	private UUID publicId;
}
