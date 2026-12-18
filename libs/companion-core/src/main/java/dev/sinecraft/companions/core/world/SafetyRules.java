package dev.sinecraft.companions.core.world;

import dev.sinecraft.companions.core.Position;

import java.util.Objects;
import java.util.Optional;

/**
 * Pure safety rules built on {@link WorldView}: deciding whether a position is safe to stand on
 * and finding the nearest safe alternative around an unsafe destination.
 * <p>
 * Standing positions assume an entity occupying the block cell at its feet plus the cell above
 * it (a two-block tall clearance), which covers every vanilla companion-sized mob.
 */
public final class SafetyRules {
	private SafetyRules() {
	}

	/** True if an entity can stand at {@code position} without suffocating or taking hazard damage. */
	public static boolean isSafeStanding(WorldView world, Position position) {
		Objects.requireNonNull(world, "world");
		Objects.requireNonNull(position, "position");
		Position head = position.above();
		return world.isLoaded(position)
				&& world.hasSolidFloor(position)
				&& world.isPassable(position)
				&& world.isPassable(head)
				&& !world.isHazard(position)
				&& !world.isHazard(head);
	}

	/**
	 * Searches for a safe standing position near {@code origin}. Candidates are checked ring by
	 * ring (Chebyshev horizontal distance) so closer positions win; within a ring, positions at
	 * the origin's level are preferred, then one block up, one block down, and so on.
	 *
	 * @return the nearest safe position, or empty if none exists within the search radius
	 */
	public static Optional<Position> findSafeStandingNear(WorldView world, Position origin, int horizontalRadius, int verticalRadius) {
		Objects.requireNonNull(world, "world");
		Objects.requireNonNull(origin, "origin");
		if (horizontalRadius < 0 || verticalRadius < 0) {
			return Optional.empty();
		}
		Position base = origin.blockPosition();
		for (int ring = 0; ring <= horizontalRadius; ring++) {
			for (int dy : verticalOffsets(verticalRadius)) {
				for (int dx = -ring; dx <= ring; dx++) {
					for (int dz = -ring; dz <= ring; dz++) {
						if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) {
							continue;
						}
						Position candidate = base.offset(dx, dy, dz);
						if (isSafeStanding(world, candidate)) {
							return Optional.of(candidate);
						}
					}
				}
			}
		}
		return Optional.empty();
	}

	/**
	 * Resolves a desired destination to a safe standing position: the destination itself when it
	 * is safe, otherwise the nearest safe position within one block horizontally and vertically.
	 * An empty result means no safe spot was found and the companion should stay put.
	 */
	public static Optional<Position> safeStandingTarget(WorldView world, Position desired) {
		Objects.requireNonNull(world, "world");
		Objects.requireNonNull(desired, "desired");
		if (isSafeStanding(world, desired)) {
			return Optional.of(desired);
		}
		return findSafeStandingNear(world, desired, 1, 1);
	}

	private static int[] verticalOffsets(int verticalRadius) {
		int[] offsets = new int[verticalRadius * 2 + 1];
		offsets[0] = 0;
		int index = 1;
		for (int step = 1; step <= verticalRadius; step++) {
			offsets[index++] = step;
			offsets[index++] = -step;
		}
		return offsets;
	}
}
