package br.com.graduaai.model.support;

import java.time.Instant;

public interface Removable {
	Instant getRemovedAt();

	void setRemovedAt(Instant removedAt);

	default boolean isRemoved() {
		return getRemovedAt() != null;
	}
}
