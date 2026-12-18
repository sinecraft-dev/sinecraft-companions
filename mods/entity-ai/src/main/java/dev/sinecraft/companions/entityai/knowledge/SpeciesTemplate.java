package dev.sinecraft.companions.entityai.knowledge;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Structured knowledge of one species: food, instinctive relations, available capabilities, thresholds and
 * sensing channels. Templates are read-only facts; an entity's experiences never change them.
 */
public record SpeciesTemplate(String speciesId, Set<String> food, Set<String> prey, Set<String> hostile,
		Set<String> friendly, Set<String> neutral, Set<String> capabilities, Map<String, Double> thresholds,
		Map<String, SensingChannel> sensingChannels) {
	public SpeciesTemplate {
		if (speciesId == null || speciesId.isBlank()) {
			throw new IllegalArgumentException("speciesId is required");
		}
		food = Set.copyOf(Objects.requireNonNull(food, "food"));
		prey = Set.copyOf(Objects.requireNonNull(prey, "prey"));
		hostile = Set.copyOf(Objects.requireNonNull(hostile, "hostile"));
		friendly = Set.copyOf(Objects.requireNonNull(friendly, "friendly"));
		neutral = Set.copyOf(Objects.requireNonNull(neutral, "neutral"));
		capabilities = Set.copyOf(Objects.requireNonNull(capabilities, "capabilities"));
		thresholds = Map.copyOf(Objects.requireNonNull(thresholds, "thresholds"));
		sensingChannels = Map.copyOf(Objects.requireNonNull(sensingChannels, "sensingChannels"));
	}

	/** Returns the instinctive relation of this species towards the given species. */
	public Relation relationTo(String targetSpeciesId) {
		if (targetSpeciesId == null || targetSpeciesId.isBlank()) {
			return Relation.NEUTRAL;
		}
		if (prey.contains(targetSpeciesId)) {
			return Relation.PREY;
		}
		if (hostile.contains(targetSpeciesId)) {
			return Relation.HOSTILE;
		}
		if (friendly.contains(targetSpeciesId)) {
			return Relation.FRIENDLY;
		}
		return Relation.NEUTRAL;
	}

	public static Builder builder(String speciesId) {
		return new Builder(speciesId);
	}

	/** Mutable builder used by configuration loaders and tests. */
	public static final class Builder {
		private final String speciesId;
		private final Set<String> food = new LinkedHashSet<>();
		private final Set<String> prey = new LinkedHashSet<>();
		private final Set<String> hostile = new LinkedHashSet<>();
		private final Set<String> friendly = new LinkedHashSet<>();
		private final Set<String> neutral = new LinkedHashSet<>();
		private final Set<String> capabilities = new LinkedHashSet<>();
		private final Map<String, Double> thresholds = new LinkedHashMap<>();
		private final Map<String, SensingChannel> sensingChannels = new LinkedHashMap<>();

		private Builder(String speciesId) {
			if (speciesId == null || speciesId.isBlank()) {
				throw new IllegalArgumentException("speciesId is required");
			}
			this.speciesId = speciesId;
		}

		public Builder food(String... ids) {
			food.addAll(Set.of(ids));
			return this;
		}

		public Builder prey(String... ids) {
			prey.addAll(Set.of(ids));
			return this;
		}

		public Builder hostile(String... ids) {
			hostile.addAll(Set.of(ids));
			return this;
		}

		public Builder friendly(String... ids) {
			friendly.addAll(Set.of(ids));
			return this;
		}

		public Builder neutral(String... ids) {
			neutral.addAll(Set.of(ids));
			return this;
		}

		public Builder capabilities(String... ids) {
			capabilities.addAll(Set.of(ids));
			return this;
		}

		public Builder threshold(String key, double value) {
			thresholds.put(Objects.requireNonNull(key, "key"), value);
			return this;
		}

		public Builder sensing(SensingChannel channel) {
			Objects.requireNonNull(channel, "channel");
			sensingChannels.put(channel.channel(), channel);
			return this;
		}

		public SpeciesTemplate build() {
			return new SpeciesTemplate(speciesId, food, prey, hostile, friendly, neutral, capabilities, thresholds,
					sensingChannels);
		}
	}
}
