package dev.sinecraft.companions.entityai.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** The model picked one capability id and raw arguments. Arguments are not trusted until validated. */
public record ModelChoice(String capabilityId, Map<String, Object> arguments) {
	public ModelChoice {
		arguments = arguments == null ? Map.of() : new LinkedHashMap<>(arguments);
	}

	public static ModelChoice of(String capabilityId, Map<String, Object> arguments) {
		return new ModelChoice(capabilityId, arguments);
	}
}
