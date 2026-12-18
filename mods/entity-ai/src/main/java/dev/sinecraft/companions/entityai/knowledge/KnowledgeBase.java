package dev.sinecraft.companions.entityai.knowledge;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable knowledge base shared by every entity. Updates require a confirmed {@link KnowledgeUpdate} and
 * produce a new version, so entities always read one consistent set of facts.
 */
public final class KnowledgeBase {
	private final long version;
	private final Map<String, SpeciesTemplate> templates;

	private KnowledgeBase(long version, Map<String, SpeciesTemplate> templates) {
		this.version = version;
		this.templates = Map.copyOf(templates);
	}

	public static KnowledgeBase empty() {
		return new KnowledgeBase(0, Map.of());
	}

	public long version() {
		return version;
	}

	public Optional<SpeciesTemplate> find(String speciesId) {
		return speciesId == null ? Optional.empty() : Optional.ofNullable(templates.get(speciesId));
	}

	/** Returns the capabilities registered for a species; an unknown species has none. */
	public Set<String> capabilities(String speciesId) {
		return find(speciesId).map(SpeciesTemplate::capabilities).orElse(Set.of());
	}

	/** Returns the instinctive relation between two species; unknown pairs are neutral. */
	public Relation relation(String selfSpeciesId, String targetSpeciesId) {
		return find(selfSpeciesId).map(template -> template.relationTo(targetSpeciesId)).orElse(Relation.NEUTRAL);
	}

	public boolean isFood(String speciesId, String itemId) {
		return find(speciesId).map(template -> template.food().contains(itemId)).orElse(false);
	}

	public Optional<SensingChannel> sensingChannel(String speciesId, String channel) {
		return find(speciesId).map(template -> template.sensingChannels().get(channel));
	}

	/** Returns a species threshold, or the fallback when the species or key is unknown. */
	public double threshold(String speciesId, String key, double fallback) {
		return find(speciesId)
				.map(template -> template.thresholds().getOrDefault(key, fallback))
				.orElse(fallback);
	}

	/**
	 * Applies a user-confirmed change and returns the next knowledge version.
	 *
	 * @throws IllegalArgumentException when the confirmation targets another version than this one
	 */
	public KnowledgeBase apply(KnowledgeUpdate update) {
		Objects.requireNonNull(update, "update");
		if (update.confirmedVersion() != version) {
			throw new IllegalArgumentException(
					"knowledge update confirmed version " + update.confirmedVersion() + " does not match " + version);
		}
		Map<String, SpeciesTemplate> next = new LinkedHashMap<>(templates);
		next.put(update.template().speciesId(), update.template());
		return new KnowledgeBase(version + 1, next);
	}

	/** A template change a person confirmed against one knowledge version. */
	public record KnowledgeUpdate(SpeciesTemplate template, long confirmedVersion, String confirmedBy) {
		public KnowledgeUpdate {
			Objects.requireNonNull(template, "template");
			if (confirmedBy == null || confirmedBy.isBlank()) {
				throw new IllegalArgumentException("confirmedBy is required");
			}
		}
	}
}
