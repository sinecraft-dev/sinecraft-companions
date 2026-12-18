package dev.sinecraft.companions.entityai.capability;

import java.util.Map;

/** One executable capability. Implementations are called only after sandbox validation. */
public interface Capability {
	CapabilityDescriptor descriptor();

	CapabilityResult execute(Map<String, Object> arguments);
}
