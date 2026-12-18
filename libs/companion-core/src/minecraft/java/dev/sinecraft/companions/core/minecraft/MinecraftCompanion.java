package dev.sinecraft.companions.core.minecraft;

import dev.sinecraft.companions.core.Companion;
import dev.sinecraft.companions.core.CompanionKey;
import dev.sinecraft.companions.core.Position;
import dev.sinecraft.companions.core.behavior.BehaviorContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** {@link Companion} view over a Minecraft {@link Mob}. */
public final class MinecraftCompanion implements Companion {
	private final Mob entity;
	private final CompanionKey typeId;

	MinecraftCompanion(Mob entity, CompanionKey typeId) {
		this.entity = Objects.requireNonNull(entity, "entity");
		this.typeId = Objects.requireNonNull(typeId, "typeId");
	}

	/**
	 * Wraps a mob if its entity type is bound with {@link MinecraftCompanionTypes#bind}.
	 * The returned view reads live state from the entity.
	 */
	public static Optional<MinecraftCompanion> of(Mob entity) {
		Objects.requireNonNull(entity, "entity");
		return MinecraftCompanionTypes.find(entity.getType()).map(typeId -> new MinecraftCompanion(entity, typeId));
	}

	public Mob entity() {
		return entity;
	}

	@Override
	public UUID id() {
		return entity.getUUID();
	}

	@Override
	public CompanionKey typeId() {
		return typeId;
	}

	@Override
	public Position position() {
		return new Position(entity.getX(), entity.getY(), entity.getZ());
	}

	@Override
	public Optional<Position> ownerPosition() {
		if (entity instanceof OwnableEntity ownable) {
			LivingEntity owner = ownable.getOwner();
			if (owner != null) {
				return Optional.of(new Position(owner.getX(), owner.getY(), owner.getZ()));
			}
		}
		return Optional.empty();
	}

	@Override
	public boolean isAlive() {
		return entity.isAlive();
	}

	/** Builds a behavior context for this companion using the level's current game time. */
	public BehaviorContext context() {
		return context(entity.level().getGameTime());
	}

	public BehaviorContext context(long gameTime) {
		return new BehaviorContext(this, new MinecraftWorldView(entity.level()), ownerPosition(), gameTime);
	}
}
