package dev.sinecraft.companions.entityai.memory;

import dev.sinecraft.companions.entityai.capability.CapabilityResult;

/** Raw result of one executed capability, handed to memory by the decision or orchestration listener. */
public record ActionOutcome(long tick, String capabilityId, CapabilityResult.Status status, String detail) {
	public ActionOutcome {
		if (capabilityId == null || capabilityId.isBlank()) {
			throw new IllegalArgumentException("capabilityId is required");
		}
		status = status == null ? CapabilityResult.Status.FAILED : status;
		detail = detail == null ? "" : detail;
	}
}
