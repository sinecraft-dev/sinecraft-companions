package dev.sinecraft.companions.entityai.loop;

/** Supplies the current observation. Implementations may read a simulated world or a Minecraft entity. */
@FunctionalInterface
public interface ObservationSource {
	Observation observe(long tick);
}
