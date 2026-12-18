package dev.sinecraft.companions.core;

import dev.sinecraft.companions.core.behavior.BehaviorDecision;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Listeners notified about companion lifecycle and behavior changes. This is the extension point
 * gameplay mods use for soft linkage without depending on each other: for example, a mod owning a
 * fallback behavior can react when another mod's behavior stops controlling a companion.
 */
public final class CompanionEvents {
	@FunctionalInterface
	public interface BehaviorChangedListener {
		void onBehaviorChanged(Companion companion, BehaviorDecision decision);
	}

	@FunctionalInterface
	public interface CompanionRemovedListener {
		void onCompanionRemoved(UUID companionId);
	}

	private final List<BehaviorChangedListener> behaviorChangedListeners = new CopyOnWriteArrayList<>();
	private final List<CompanionRemovedListener> companionRemovedListeners = new CopyOnWriteArrayList<>();

	public void onBehaviorChanged(BehaviorChangedListener listener) {
		Objects.requireNonNull(listener, "listener");
		behaviorChangedListeners.add(listener);
	}

	public void onCompanionRemoved(CompanionRemovedListener listener) {
		Objects.requireNonNull(listener, "listener");
		companionRemovedListeners.add(listener);
	}

	public void fireBehaviorChanged(Companion companion, BehaviorDecision decision) {
		for (BehaviorChangedListener listener : behaviorChangedListeners) {
			listener.onBehaviorChanged(companion, decision);
		}
	}

	public void fireCompanionRemoved(UUID companionId) {
		for (CompanionRemovedListener listener : companionRemovedListeners) {
			listener.onCompanionRemoved(companionId);
		}
	}
}
