package dev.sinecraft.companions.core.world;

import dev.sinecraft.companions.core.Position;

/**
 * Minimal platform-neutral view of the world used by safety and movement rules.
 * <p>
 * All queries take the position of an entity's feet. Implementations must be cheap enough to be
 * called a few times per companion per tick.
 */
public interface WorldView {
	/** True if the chunk containing the position is loaded and the position is within build limits. */
	boolean isLoaded(Position position);

	/** True if an entity can occupy the block cell containing the position (air or non-solid). */
	boolean isPassable(Position position);

	/** True if the block cell directly below the position provides solid ground. */
	boolean hasSolidFloor(Position position);

	/** True if the block cell containing the position hurts entities (lava, fire, cactus, ...). */
	boolean isHazard(Position position);
}
