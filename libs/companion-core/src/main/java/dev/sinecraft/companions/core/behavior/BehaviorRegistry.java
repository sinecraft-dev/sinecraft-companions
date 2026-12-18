package dev.sinecraft.companions.core.behavior;

import dev.sinecraft.companions.core.CompanionKey;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Registry of companion behaviors. Registration order is preserved and used as the final tie
 * breaker by {@link BehaviorArbiter}.
 */
public final class BehaviorRegistry {
	private final List<CompanionBehavior> ordered = new CopyOnWriteArrayList<>();
	private final Map<CompanionKey, CompanionBehavior> byId = new ConcurrentHashMap<>();
	private final List<Consumer<CompanionBehavior>> listeners = new CopyOnWriteArrayList<>();

	/**
	 * Registers a behavior.
	 *
	 * @throws IllegalStateException if a behavior with the same id is already registered
	 */
	public CompanionBehavior register(CompanionBehavior behavior) {
		Objects.requireNonNull(behavior, "behavior");
		Objects.requireNonNull(behavior.id(), "behavior.id()");
		if (byId.putIfAbsent(behavior.id(), behavior) != null) {
			throw new IllegalStateException("Behavior already registered: " + behavior.id());
		}
		ordered.add(behavior);
		for (Consumer<CompanionBehavior> listener : listeners) {
			listener.accept(behavior);
		}
		return behavior;
	}

	public Optional<CompanionBehavior> find(CompanionKey id) {
		Objects.requireNonNull(id, "id");
		return Optional.ofNullable(byId.get(id));
	}

	/** All registered behaviors in registration order. */
	public List<CompanionBehavior> all() {
		return List.copyOf(ordered);
	}

	public int size() {
		return ordered.size();
	}

	public void onRegister(Consumer<CompanionBehavior> listener) {
		Objects.requireNonNull(listener, "listener");
		listeners.add(listener);
	}
}
