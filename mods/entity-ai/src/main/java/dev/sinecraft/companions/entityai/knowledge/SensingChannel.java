package dev.sinecraft.companions.entityai.knowledge;

import java.util.Objects;

/** One sensing channel a species can use, with its reach, occlusion rule and cost. */
public record SensingChannel(String channel, double range, boolean requiresLineOfSight, double cost) {
	public SensingChannel {
		if (channel == null || channel.isBlank()) {
			throw new IllegalArgumentException("channel is required");
		}
		Objects.requireNonNull(channel, "channel");
		if (range <= 0) {
			throw new IllegalArgumentException("range must be > 0");
		}
		if (cost < 0) {
			throw new IllegalArgumentException("cost must be >= 0");
		}
	}
}
