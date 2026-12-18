package dev.sinecraft.companions.entityai.memory;

/** Mid-term physical state stored in memory: body values and current movement posture. */
public record PhysicalState(double health, double maxHealth, double armor, double food, double energy,
		String posture) {
	public PhysicalState {
		if (health < 0 || maxHealth < 0 || armor < 0 || food < 0 || energy < 0) {
			throw new IllegalArgumentException("physical values must be >= 0");
		}
		posture = posture == null || posture.isBlank() ? "standing" : posture;
	}

	public static PhysicalState full(double maxHealth) {
		return new PhysicalState(maxHealth, maxHealth, 0, 20, 100, "standing");
	}

	/** Returns the fraction of health remaining, or 0 when the maximum is zero. */
	public double healthFraction() {
		return maxHealth <= 0 ? 0 : health / maxHealth;
	}
}
