package dev.sinecraft.companions.core.world;

import dev.sinecraft.companions.core.Position;

/**
 * Distances at which a companion stops following freely and is recalled to its owner or anchor.
 *
 * @param leashDistance    distance beyond which the companion should return towards its owner
 * @param teleportDistance distance beyond which the companion is considered lost and is recalled
 *                         directly to its owner
 */
public record LeashRule(double leashDistance, double teleportDistance) {
	public static final LeashRule DEFAULT = new LeashRule(16.0, 32.0);

	public LeashRule {
		if (!(leashDistance > 0.0) || !Double.isFinite(leashDistance)) {
			throw new IllegalArgumentException("leashDistance must be positive and finite: " + leashDistance);
		}
		if (!(teleportDistance >= leashDistance) || !Double.isFinite(teleportDistance)) {
			throw new IllegalArgumentException("teleportDistance must be >= leashDistance: " + teleportDistance);
		}
	}

	public LeashStatus evaluate(Position self, Position owner) {
		double distance = self.distanceTo(owner);
		if (distance >= teleportDistance) {
			return LeashStatus.LOST;
		}
		if (distance > leashDistance) {
			return LeashStatus.RECALL;
		}
		return LeashStatus.WITHIN;
	}
}
