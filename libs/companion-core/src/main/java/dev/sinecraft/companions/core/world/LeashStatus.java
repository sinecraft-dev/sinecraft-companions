package dev.sinecraft.companions.core.world;

/** Result of evaluating a {@link LeashRule} for a companion relative to its owner or anchor. */
public enum LeashStatus {
	/** Comfortably close to the owner; free to follow or wander normally. */
	WITHIN,
	/** Beyond the leash distance; the companion should head back towards the owner. */
	RECALL,
	/** Beyond the teleport distance; the companion should be teleported back to the owner. */
	LOST
}
