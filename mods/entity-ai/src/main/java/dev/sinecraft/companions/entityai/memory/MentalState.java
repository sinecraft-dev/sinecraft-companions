package dev.sinecraft.companions.entityai.memory;

/** Mid-term mental state stored in memory: devotion to the owner, tameness and emotion valence. */
public record MentalState(double devotion, double tameness, double emotion) {
	public static MentalState neutral() {
		return new MentalState(0, 0, 0);
	}
}
