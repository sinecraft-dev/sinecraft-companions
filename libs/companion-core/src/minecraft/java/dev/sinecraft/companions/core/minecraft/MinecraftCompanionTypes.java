package dev.sinecraft.companions.core.minecraft;

import dev.sinecraft.companions.core.CompanionCore;
import dev.sinecraft.companions.core.CompanionKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Binds Minecraft entity types to companion types registered in the core registry, so any mob can
 * be treated as a companion by {@link MinecraftCompanion}.
 */
public final class MinecraftCompanionTypes {
	private static final Map<EntityType<?>, CompanionKey> BINDINGS = new ConcurrentHashMap<>();

	private MinecraftCompanionTypes() {
	}

	/**
	 * Binds an entity type to a companion type.
	 *
	 * @throws IllegalArgumentException if the companion type is not registered in the core registry
	 * @throws IllegalStateException    if the entity type is already bound to a different companion type
	 */
	public static CompanionKey bind(EntityType<?> entityType, CompanionKey companionTypeId) {
		Objects.requireNonNull(entityType, "entityType");
		Objects.requireNonNull(companionTypeId, "companionTypeId");
		if (!CompanionCore.runtime().companionTypes().contains(companionTypeId)) {
			throw new IllegalArgumentException(
					"Register companion type in the core registry before binding it: " + companionTypeId);
		}
		CompanionKey existing = BINDINGS.putIfAbsent(entityType, companionTypeId);
		if (existing != null && !existing.equals(companionTypeId)) {
			throw new IllegalStateException("Entity type " + entityType + " is already bound to companion type " + existing);
		}
		return companionTypeId;
	}

	public static Optional<CompanionKey> find(EntityType<?> entityType) {
		Objects.requireNonNull(entityType, "entityType");
		return Optional.ofNullable(BINDINGS.get(entityType));
	}

	/** Wraps a mob if its entity type is bound; empty otherwise. */
	public static Optional<MinecraftCompanion> wrap(Mob entity) {
		Objects.requireNonNull(entity, "entity");
		return find(entity.getType()).map(typeId -> new MinecraftCompanion(entity, typeId));
	}

	/** Like {@link #wrap(Mob)} but throws if the entity type is not bound. */
	public static MinecraftCompanion require(Mob entity) {
		return wrap(entity).orElseThrow(() -> new IllegalArgumentException("Entity type is not bound as a companion: " + entity.getType()));
	}

	/** Removes all bindings. Intended for tests and datapack/world reloads. */
	public static void clear() {
		BINDINGS.clear();
	}
}
