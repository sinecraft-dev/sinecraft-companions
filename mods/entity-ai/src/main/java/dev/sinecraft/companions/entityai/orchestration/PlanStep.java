package dev.sinecraft.companions.entityai.orchestration;

import java.util.Map;
import java.util.Objects;

/** One capability call in an orchestrated plan. */
public record PlanStep(String capabilityId, Map<String, Object> arguments) {
	public PlanStep {
		if (capabilityId == null || capabilityId.isBlank()) {
			throw new IllegalArgumentException("capabilityId is required");
		}
		arguments = Map.copyOf(Objects.requireNonNull(arguments, "arguments"));
	}

	public static PlanStep of(String capabilityId) {
		return new PlanStep(capabilityId, Map.of());
	}
}
