package dev.sinecraft.companions.core.behavior;

import dev.sinecraft.companions.core.CompanionKey;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Result of one arbitration tick for one companion.
 *
 * @param companionId      identity of the companion the decision belongs to
 * @param gameTime         tick the decision was made on
 * @param transition       what changed this tick
 * @param activeBehavior   behavior that controls the companion after this tick, if any
 * @param previousBehavior behavior that lost control this tick, if any
 * @param releaseReason    why the previous behavior lost control
 */
public record BehaviorDecision(
		UUID companionId,
		long gameTime,
		Transition transition,
		Optional<CompanionBehavior> activeBehavior,
		Optional<CompanionBehavior> previousBehavior,
		Optional<ReleaseReason> releaseReason) {

	public BehaviorDecision {
		Objects.requireNonNull(companionId, "companionId");
		Objects.requireNonNull(transition, "transition");
		Objects.requireNonNull(activeBehavior, "activeBehavior");
		Objects.requireNonNull(previousBehavior, "previousBehavior");
		Objects.requireNonNull(releaseReason, "releaseReason");
	}

	public boolean hasActiveBehavior() {
		return activeBehavior.isPresent();
	}

	public Optional<CompanionKey> activeId() {
		return activeBehavior.map(CompanionBehavior::id);
	}
}
