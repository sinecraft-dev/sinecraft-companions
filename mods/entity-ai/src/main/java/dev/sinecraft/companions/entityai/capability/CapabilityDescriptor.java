package dev.sinecraft.companions.entityai.capability;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Declarative description of one capability exposed to the decision model. */
public record CapabilityDescriptor(String id, String description, String cost, List<ParameterSpec> parameters) {
	public CapabilityDescriptor {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("capability id is required");
		}
		Objects.requireNonNull(description, "description");
		cost = cost == null ? "" : cost;
		parameters = List.copyOf(Objects.requireNonNull(parameters, "parameters"));
	}

	public static CapabilityDescriptor of(String id, String description, ParameterSpec... parameters) {
		return new CapabilityDescriptor(id, description, "", List.of(parameters));
	}

	public static CapabilityDescriptor of(String id, String description, String cost, ParameterSpec... parameters) {
		return new CapabilityDescriptor(id, description, cost, List.of(parameters));
	}

	public Map<String, Object> toJsonSchema() {
		Map<String, Object> properties = new LinkedHashMap<>();
		List<String> required = new ArrayList<>();
		for (ParameterSpec parameter : parameters) {
			Map<String, Object> property = new LinkedHashMap<>();
			property.put("type", switch (parameter.type()) {
				case NUMBER, INTEGER -> "number";
				case STRING -> "string";
				case BOOLEAN -> "boolean";
			});
			if (parameter.min() != null) {
				property.put("minimum", parameter.min());
			}
			if (parameter.max() != null) {
				property.put("maximum", parameter.max());
			}
			property.put("description", parameter.description());
			properties.put(parameter.name(), property);
			if (parameter.required()) {
				required.add(parameter.name());
			}
		}
		Map<String, Object> schema = new LinkedHashMap<>();
		schema.put("type", "object");
		schema.put("properties", properties);
		schema.put("required", required);
		schema.put("additionalProperties", false);
		return schema;
	}

	public Map<String, Object> toToolDefinition() {
		Map<String, Object> function = new LinkedHashMap<>();
		function.put("name", id);
		String fullDescription = cost.isBlank() ? description : description + " Cost: " + cost;
		function.put("description", fullDescription);
		function.put("parameters", toJsonSchema());
		Map<String, Object> tool = new LinkedHashMap<>();
		tool.put("type", "function");
		tool.put("function", function);
		return tool;
	}
}
