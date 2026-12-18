package dev.sinecraft.companions.core;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Type-checked service registry keyed by {@link CompanionKey}. Gameplay mods expose optional
 * capabilities here so other mods can discover them at runtime instead of depending on each other.
 */
public final class CompanionServices {
	private final Map<CompanionKey, Object> services = new ConcurrentHashMap<>();

	/**
	 * Publishes a service.
	 *
	 * @throws IllegalStateException if a service with the same key is already registered
	 */
	public <T> T register(CompanionKey key, T service) {
		Objects.requireNonNull(key, "key");
		Objects.requireNonNull(service, "service");
		if (services.putIfAbsent(key, service) != null) {
			throw new IllegalStateException("Companion service already registered: " + key);
		}
		return service;
	}

	public Optional<Object> find(CompanionKey key) {
		Objects.requireNonNull(key, "key");
		return Optional.ofNullable(services.get(key));
	}

	public <T> Optional<T> find(CompanionKey key, Class<T> type) {
		Objects.requireNonNull(key, "key");
		Objects.requireNonNull(type, "type");
		Object service = services.get(key);
		return type.isInstance(service) ? Optional.of(type.cast(service)) : Optional.empty();
	}

	public <T> T require(CompanionKey key, Class<T> type) {
		return find(key, type).orElseThrow(() -> new IllegalStateException(
				"No companion service registered for " + key + " of type " + type.getName()));
	}

	public boolean contains(CompanionKey key) {
		Objects.requireNonNull(key, "key");
		return services.containsKey(key);
	}
}
