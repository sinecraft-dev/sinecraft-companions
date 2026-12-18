package dev.sinecraft.companions.entityai.loop;

/** Structured snapshot of what the entity currently knows, rendered as text for the model. */
public record Observation(long tick, String text) {
	public Observation {
		text = text == null ? "" : text;
	}
}
