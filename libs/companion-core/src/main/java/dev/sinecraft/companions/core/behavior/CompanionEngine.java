package dev.sinecraft.companions.core.behavior;

import dev.sinecraft.companions.core.CompanionEvents;

import java.util.Objects;
import java.util.UUID;

/**
 * Drives companion behaviors: runs arbitration for one companion and dispatches the resulting
 * behavior callbacks and {@link CompanionEvents}.
 */
public final class CompanionEngine {
	private final BehaviorRegistry behaviors;
	private final BehaviorArbiter arbiter;
	private final CompanionEvents events;

	public CompanionEngine(BehaviorRegistry behaviors, BehaviorArbiter arbiter, CompanionEvents events) {
		this.behaviors = Objects.requireNonNull(behaviors, "behaviors");
		this.arbiter = Objects.requireNonNull(arbiter, "arbiter");
		this.events = Objects.requireNonNull(events, "events");
	}

	/** Runs one arbitration tick for the context's companion and invokes behavior callbacks. */
	public BehaviorDecision tick(BehaviorContext context) {
		Objects.requireNonNull(context, "context");
		BehaviorDecision decision = arbiter.tick(context, behaviors.all());
		dispatch(context, decision);
		return decision;
	}

	private void dispatch(BehaviorContext context, BehaviorDecision decision) {
		boolean changed = decision.transition() == Transition.ACQUIRED
				|| decision.transition() == Transition.SWITCHED
				|| decision.transition() == Transition.RELEASED;
		if (decision.previousBehavior().isPresent()) {
			ReleaseReason reason = decision.releaseReason().orElse(ReleaseReason.COMPLETED);
			decision.previousBehavior().get().onRelease(context, reason);
		}
		if (decision.activeBehavior().isPresent()) {
			CompanionBehavior active = decision.activeBehavior().get();
			if (changed) {
				active.onAcquire(context);
			}
			active.onTick(context);
		}
		if (changed) {
			events.fireBehaviorChanged(context.companion(), decision);
		}
	}

	/** Drops all state for a companion and notifies {@link CompanionEvents} listeners. */
	public void remove(UUID companionId) {
		Objects.requireNonNull(companionId, "companionId");
		arbiter.remove(companionId);
		events.fireCompanionRemoved(companionId);
	}

	public BehaviorArbiter arbiter() {
		return arbiter;
	}
}
