package dev.sinecraft.companions.entityai.capability;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Ordered registry of capabilities available to one agent. */
public final class CapabilityRegistry {
	private final Map<String, Capability> capabilities = new LinkedHashMap<>();

	public void register(Capability capability) {
		Objects.requireNonNull(capability, "capability");
		String id = capability.descriptor().id();
		if (capabilities.putIfAbsent(id, capability) != null) {
			throw new IllegalArgumentException("Duplicate capability id: " + id);
		}
	}

	public Optional<Capability> find(String id) {
		return Optional.ofNullable(capabilities.get(id));
	}

	public Collection<Capability> all() {
		return capabilities.values();
	}

	public List<CapabilityDescriptor> descriptors() {
		List<CapabilityDescriptor> result = new ArrayList<>();
		for (Capability capability : capabilities.values()) {
			result.add(capability.descriptor());
		}
		return result;
	}
}
