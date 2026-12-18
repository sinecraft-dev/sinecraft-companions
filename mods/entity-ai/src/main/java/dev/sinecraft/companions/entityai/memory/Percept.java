package dev.sinecraft.companions.entityai.memory;

import java.util.Objects;
import java.util.UUID;

/** One short-term perception of an entity at a known position; expires after its TTL. */
public record Percept(String id, long tick, UUID subjectId, String subjectType, double x, double y, double z,
		int ttlTicks) {
	public Percept {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("percept id is required");
		}
		Objects.requireNonNull(subjectId, "subjectId");
		if (subjectType == null || subjectType.isBlank()) {
			throw new IllegalArgumentException("subjectType is required");
		}
		if (ttlTicks < 1) {
			throw new IllegalArgumentException("ttlTicks must be >= 1");
		}
	}

	public boolean expired(long nowTick) {
		return nowTick - tick >= ttlTicks;
	}
}
