package dev.sinecraft.companions.core.behavior;

import dev.sinecraft.companions.core.CompanionKey;

import java.util.Optional;

/**
 * A behavior that can compete for control of a companion. Behaviors are registered once (usually
 * during mod initialization) and are ticked by the {@link BehaviorArbiter} through
 * {@link CompanionEngine}.
 * <p>
 * Only one behavior drives a companion at a time. Each tick the arbiter asks every behavior for a
 * {@link BehaviorRequest}; the highest-priority requester wins. A behavior that is already active
 * wins ties, so behaviors should only ask for control while they actually want to act.
 */
public interface CompanionBehavior {
	CompanionKey id();

	/**
	 * Called every tick for every companion. Return a request to compete for control, or
	 * {@link Optional#empty()} when this behavior does not want to act right now.
	 */
	Optional<BehaviorRequest> request(BehaviorContext context);

	/**
	 * Minimum number of ticks this behavior keeps control after acquiring it before a higher
	 * priority behavior may preempt it. It is still released if it stops requesting control.
	 */
	default int minHoldTicks() {
		return 0;
	}

	/** Ticks this behavior must wait after being released before it can request control again. */
	default int cooldownTicks() {
		return 0;
	}

	/** Called once when this behavior becomes the active behavior. */
	default void onAcquire(BehaviorContext context) {
	}

	/** Called every tick while this behavior is active. */
	default void onTick(BehaviorContext context) {
	}

	/** Called once when this behavior stops being the active behavior. */
	default void onRelease(BehaviorContext context, ReleaseReason reason) {
	}
}
