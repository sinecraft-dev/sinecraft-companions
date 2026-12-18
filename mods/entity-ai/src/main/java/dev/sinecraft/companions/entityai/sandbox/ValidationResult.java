package dev.sinecraft.companions.entityai.sandbox;

import dev.sinecraft.companions.entityai.capability.Capability;
import java.util.Map;

public record ValidationResult(boolean accepted, Capability capability, Map<String, Object> arguments, String reason) {
	public ValidationResult {
		arguments = arguments == null ? Map.of() : Map.copyOf(arguments);
		reason = reason == null ? "" : reason;
	}

	public static ValidationResult accepted(Capability capability, Map<String, Object> arguments) {
		return new ValidationResult(true, capability, arguments, "");
	}

	public static ValidationResult rejected(String reason) {
		return new ValidationResult(false, null, Map.of(), reason);
	}
}
