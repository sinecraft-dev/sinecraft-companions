package dev.sinecraft.companions.entityai.decision;

import dev.sinecraft.companions.entityai.memory.MentalState;

/**
 * Thresholds and weights used by the decision engine. Gameplay mods supply these values; the framework keeps no
 * gameplay numbers of its own.
 */
public record DecisionConfig(double baseDangerTolerance, double devotionDangerAllowance,
		double tamenessObedienceThreshold, double devotionHoldThreshold, double aggroThreshold, String escapeGoalType) {
	public DecisionConfig {
		if (baseDangerTolerance < 0 || devotionDangerAllowance < 0) {
			throw new IllegalArgumentException("danger tolerances must be >= 0");
		}
		if (escapeGoalType == null || escapeGoalType.isBlank()) {
			throw new IllegalArgumentException("escapeGoalType is required");
		}
	}

	/**
	 * Returns the danger the entity may tolerate. Devotion widens the limit only while tameness reaches the
	 * obedience threshold, because low tameness means the bond cannot reliably carry the devotion.
	 */
	public double toleratedDanger(MentalState mental) {
		double tolerance = baseDangerTolerance;
		if (mental.tameness() >= tamenessObedienceThreshold && mental.devotion() >= devotionHoldThreshold) {
			tolerance += devotionDangerAllowance;
		}
		return tolerance;
	}
}
