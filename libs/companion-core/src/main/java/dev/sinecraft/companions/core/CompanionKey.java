package dev.sinecraft.companions.core;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Namespaced identifier used for companion types, behaviors, traits and services owned by the suite.
 * <p>
 * Format is {@code namespace:path}, e.g. {@code companion_follow:follow}. The core library never
 * hard-codes keys owned by gameplay mods; it only validates and compares them.
 */
public record CompanionKey(String namespace, String path) implements Comparable<CompanionKey> {
	private static final Pattern NAMESPACE_PATTERN = Pattern.compile("[a-z0-9_.-]+");
	private static final Pattern PATH_PATTERN = Pattern.compile("[a-z0-9_./-]+");

	public CompanionKey {
		Objects.requireNonNull(namespace, "namespace");
		Objects.requireNonNull(path, "path");
		if (!NAMESPACE_PATTERN.matcher(namespace).matches()) {
			throw new IllegalArgumentException("Invalid companion key namespace: '" + namespace + "'");
		}
		if (!PATH_PATTERN.matcher(path).matches()) {
			throw new IllegalArgumentException("Invalid companion key path: '" + path + "'");
		}
	}

	public static CompanionKey of(String namespace, String path) {
		return new CompanionKey(namespace, path);
	}

	public static CompanionKey parse(String value) {
		Objects.requireNonNull(value, "value");
		int separator = value.indexOf(':');
		if (separator <= 0 || separator == value.length() - 1) {
			throw new IllegalArgumentException("Expected 'namespace:path' companion key but got '" + value + "'");
		}
		return new CompanionKey(value.substring(0, separator), value.substring(separator + 1));
	}

	@Override
	public String toString() {
		return namespace + ":" + path;
	}

	@Override
	public int compareTo(CompanionKey other) {
		int byNamespace = namespace.compareTo(other.namespace);
		return byNamespace != 0 ? byNamespace : path.compareTo(other.path);
	}
}
