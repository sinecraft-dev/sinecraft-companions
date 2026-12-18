package dev.sinecraft.companions.entityai.memory;

import dev.sinecraft.companions.entityai.orchestration.Priority;
import java.util.Objects;
import java.util.UUID;

/** One structured long-term goal stored in an entity's memory. */
public record Goal(String id, String type, UUID targetId, String targetType, double value, Priority priority,
		long createdTick, long expiresAtTick) {
	public Goal {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("goal id is required");
		}
		if (type == null || type.isBlank()) {
			throw new IllegalArgumentException("goal type is required");
		}
		Objects.requireNonNull(priority, "priority");
	}

	public boolean expired(long tick) {
		return expiresAtTick > 0 && tick >= expiresAtTick;
	}
}
