package dev.sinecraft.companions.core;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Registry of companion types. Gameplay mods register their types during mod initialization;
 * other mods query the registry to inspect traits without hard dependencies.
 */
public final class CompanionRegistry {
	private final Map<CompanionKey, CompanionType> types = new ConcurrentHashMap<>();
	private final List<Consumer<CompanionType>> listeners = new CopyOnWriteArrayList<>();

	/**
	 * Registers a companion type.
	 *
	 * @throws IllegalStateException if a type with the same id is already registered
	 */
	public CompanionType register(CompanionType type) {
		Objects.requireNonNull(type, "type");
		if (types.putIfAbsent(type.id(), type) != null) {
			throw new IllegalStateException("Companion type already registered: " + type.id());
		}
		for (Consumer<CompanionType> listener : listeners) {
			listener.accept(type);
		}
		return type;
	}

	public Optional<CompanionType> find(CompanionKey id) {
		Objects.requireNonNull(id, "id");
		return Optional.ofNullable(types.get(id));
	}

	/** Returns the registered type or throws if absent. */
	public CompanionType require(CompanionKey id) {
		return find(id).orElseThrow(() -> new IllegalArgumentException("Unknown companion type: " + id));
	}

	public boolean contains(CompanionKey id) {
		Objects.requireNonNull(id, "id");
		return types.containsKey(id);
	}

	public Set<CompanionType> all() {
		return Set.copyOf(types.values());
	}

	public int size() {
		return types.size();
	}

	/** Registers a listener invoked for every type registered after this call. */
	public void onRegister(Consumer<CompanionType> listener) {
		Objects.requireNonNull(listener, "listener");
		listeners.add(listener);
	}
}
