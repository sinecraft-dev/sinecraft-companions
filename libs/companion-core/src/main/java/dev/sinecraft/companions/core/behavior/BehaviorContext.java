package dev.sinecraft.companions.core.behavior;

import dev.sinecraft.companions.core.Companion;
import dev.sinecraft.companions.core.Position;
import dev.sinecraft.companions.core.world.WorldView;

import java.util.Objects;
import java.util.Optional;

/**
 * Per-tick snapshot passed to behaviors and to the arbitration rules.
 *
 * @param companion     the companion being ticked
 * @param world         world queries used by behaviors and safety rules
 * @param ownerPosition current owner/anchor position, if the companion has one
 * @param gameTime      world game time in ticks
 */
public record BehaviorContext(Companion companion, WorldView world, Optional<Position> ownerPosition, long gameTime) {
	public BehaviorContext {
		Objects.requireNonNull(companion, "companion");
		Objects.requireNonNull(world, "world");
		ownerPosition = ownerPosition == null ? Optional.empty() : ownerPosition;
	}

	public static BehaviorContext of(Companion companion, WorldView world, long gameTime) {
		Objects.requireNonNull(companion, "companion");
		return new BehaviorContext(companion, world, companion.ownerPosition(), gameTime);
	}

	public Position selfPosition() {
		return companion.position();
	}
}
