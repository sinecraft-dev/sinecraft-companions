package dev.sinecraft.companions.entityai.capability;

/** Schema of one capability parameter. Range bounds are optional and inclusive. */
public record ParameterSpec(
		String name,
		ParameterType type,
		String description,
		boolean required,
		Double min,
		Double max) {
	public ParameterSpec {
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("parameter name is required");
		}
		if (type == null) {
			throw new IllegalArgumentException("parameter type is required");
		}
		if (min != null && max != null && min > max) {
			throw new IllegalArgumentException("min cannot exceed max for " + name);
		}
	}

	public static ParameterSpec number(String name, String description, double min, double max) {
		return new ParameterSpec(name, ParameterType.NUMBER, description, true, min, max);
	}

	public static ParameterSpec integer(String name, String description, int min, int max) {
		return new ParameterSpec(name, ParameterType.INTEGER, description, true, (double) min, (double) max);
	}

	public static ParameterSpec optionalInteger(String name, String description, int min, int max) {
		return new ParameterSpec(name, ParameterType.INTEGER, description, false, (double) min, (double) max);
	}

	public static ParameterSpec text(String name, String description) {
		return new ParameterSpec(name, ParameterType.STRING, description, true, null, null);
	}

	public static ParameterSpec optionalText(String name, String description) {
		return new ParameterSpec(name, ParameterType.STRING, description, false, null, null);
	}

	public static ParameterSpec bool(String name, String description) {
		return new ParameterSpec(name, ParameterType.BOOLEAN, description, true, null, null);
	}

	public static ParameterSpec optionalBool(String name, String description) {
		return new ParameterSpec(name, ParameterType.BOOLEAN, description, false, null, null);
	}
}
