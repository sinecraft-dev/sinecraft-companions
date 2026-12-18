package dev.sinecraft.companions.entityai.loop;

import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import java.util.Map;

/** One executed or rejected decision in short-term memory. */
public record MemoryEntry(long tick, String capabilityId, Map<String, Object> arguments,
		CapabilityResult.Status status, String detail) {
	public MemoryEntry {
		arguments = arguments == null ? Map.of() : Map.copyOf(arguments);
		detail = detail == null ? "" : detail;
	}

	public String describe() {
		return "tick=" + tick + " " + capabilityId + arguments + " -> " + status
				+ (detail.isBlank() ? "" : " (" + detail + ")");
	}
}
