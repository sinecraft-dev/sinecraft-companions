package dev.sinecraft.companions.entityai.sandbox;

import dev.sinecraft.companions.entityai.capability.Capability;
import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.ParameterSpec;
import dev.sinecraft.companions.entityai.capability.ParameterType;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * MC rule sandbox: only registered allow-listed capabilities run, with schema-checked arguments.
 * It does not choose actions and never mutates world state.
 */
public final class CapabilitySandbox {
	private final CapabilityRegistry registry;
	private final Set<String> allowedIds;

	public CapabilitySandbox(CapabilityRegistry registry, Set<String> allowedIds) {
		this.registry = Objects.requireNonNull(registry, "registry");
		this.allowedIds = Set.copyOf(Objects.requireNonNull(allowedIds, "allowedIds"));
	}

	public ValidationResult validate(String capabilityId, Map<String, Object> rawArguments) {
		if (capabilityId == null || capabilityId.isBlank()) {
			return ValidationResult.rejected("missing capability id");
		}
		if (!allowedIds.contains(capabilityId)) {
			return ValidationResult.rejected("capability not allowed: " + capabilityId);
		}
		Optional<Capability> found = registry.find(capabilityId);
		if (found.isEmpty()) {
			return ValidationResult.rejected("unknown capability: " + capabilityId);
		}
		Capability capability = found.get();
		CapabilityDescriptor descriptor = capability.descriptor();
		Map<String, Object> arguments = rawArguments == null ? Map.of() : rawArguments;

		for (String key : arguments.keySet()) {
			boolean declared = descriptor.parameters().stream().anyMatch(parameter -> parameter.name().equals(key));
			if (!declared) {
				return ValidationResult.rejected("unknown argument '" + key + "' for " + capabilityId);
			}
		}

		Map<String, Object> normalized = new LinkedHashMap<>();
		for (ParameterSpec parameter : descriptor.parameters()) {
			Object raw = arguments.get(parameter.name());
			if (raw == null) {
				if (parameter.required()) {
					return ValidationResult.rejected("missing required argument '" + parameter.name() + "'");
				}
				continue;
			}
			Object converted = convert(parameter, raw);
			if (converted == null) {
				return ValidationResult.rejected(invalidTypeMessage(parameter, raw));
			}
			if (!withinRange(parameter, converted)) {
				return ValidationResult.rejected("argument '" + parameter.name() + "' out of range");
			}
			normalized.put(parameter.name(), converted);
		}
		return ValidationResult.accepted(capability, normalized);
	}

	private static Object convert(ParameterSpec parameter, Object raw) {
		ParameterType type = parameter.type();
		if (type == ParameterType.STRING) {
			return raw instanceof String ? raw : null;
		}
		if (type == ParameterType.BOOLEAN) {
			return raw instanceof Boolean ? raw : null;
		}
		if (!(raw instanceof Number number)) {
			return null;
		}
		double value = number.doubleValue();
		if (!Double.isFinite(value)) {
			return null;
		}
		if (type == ParameterType.NUMBER) {
			return value;
		}
		if (value != Math.rint(value)) {
			return null;
		}
		if (value < Long.MIN_VALUE || value > Long.MAX_VALUE) {
			return null;
		}
		return (long) value;
	}

	private static boolean withinRange(ParameterSpec parameter, Object value) {
		if (!(value instanceof Number number) || parameter.min() == null && parameter.max() == null) {
			return true;
		}
		double d = number.doubleValue();
		if (parameter.min() != null && d < parameter.min()) {
			return false;
		}
		return parameter.max() == null || d <= parameter.max();
	}

	private static String invalidTypeMessage(ParameterSpec parameter, Object raw) {
		return "argument '" + parameter.name() + "' expects " + parameter.type().name().toLowerCase()
				+ " but got " + raw;
	}
}
