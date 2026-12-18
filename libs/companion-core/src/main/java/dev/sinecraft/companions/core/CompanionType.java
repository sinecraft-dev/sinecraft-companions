package dev.sinecraft.companions.core;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Registration record describing a kind of companion.
 * <p>
 * Traits are free-form {@link CompanionKey} tags used for soft capability checks, e.g. a gameplay
 * mod can tag its companion type with {@code companion_follow:can_follow} and its behavior only
 * requests control for companions carrying that trait. The core owns no trait names itself.
 */
public record CompanionType(CompanionKey id, Set<CompanionKey> traits) {
	public CompanionType {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(traits, "traits");
		traits = Set.copyOf(traits);
	}

	public static CompanionType of(CompanionKey id) {
		return new CompanionType(id, Set.of());
	}

	public CompanionType withTrait(CompanionKey trait) {
		Objects.requireNonNull(trait, "trait");
		if (traits.contains(trait)) {
			return this;
		}
		Set<CompanionKey> extended = new HashSet<>(traits);
		extended.add(trait);
		return new CompanionType(id, extended);
	}

	public boolean hasTrait(CompanionKey trait) {
		return traits.contains(trait);
	}
}
