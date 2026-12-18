package dev.sinecraft.companions.core;

import java.util.Optional;
import java.util.UUID;

/**
 * Read-only view of a live companion, independent of the game platform.
 * <p>
 * Platform adapters (see the {@code minecraft} package in each loader project) wrap a Minecraft
 * entity and implement this interface; gameplay code only depends on this abstraction.
 */
public interface Companion {
	UUID id();

	CompanionKey typeId();

	Position position();

	/** Position of the companion's owner (or home anchor standing in for an owner), if any. */
	default Optional<Position> ownerPosition() {
		return Optional.empty();
	}

	default boolean isAlive() {
		return true;
	}
}
