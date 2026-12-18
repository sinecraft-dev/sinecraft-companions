package dev.sinecraft.companions.entityai.fabric;

import dev.sinecraft.companions.entityai.worldmemory.WorldMemory;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

/**
 * Maps the vanilla entity identity and type onto the world memory adapter. The mapping is stable for
 * the lifetime of one entity and never writes a Minecraft type into the pure-Java world memory package.
 */
public final class WorldMemoryAdapter {

	private WorldMemoryAdapter() {
	}

	/**
	 * Folds a vanilla UUID into the long id world memory uses.
	 *
	 * <p>A UUID is 128 bits and a long is 64, so this fold loses information: two UUIDs can fold to the
	 * same long id. The fold is deterministic and stable per UUID, but it is not a lossless identity.
	 * A later slice should widen {@link WorldMemory.EntityId} to hold the UUID directly if id collisions
	 * become measurable.
	 *
	 * @param uuid vanilla entity UUID; required
	 * @return folded world memory entity id
	 */
	public static WorldMemory.EntityId toEntityId(UUID uuid) {
		long folded = uuid.getMostSignificantBits() ^ uuid.getLeastSignificantBits();
		return new WorldMemory.EntityId(folded);
	}

	/** Returns the vanilla entity type id string, for example {@code minecraft:rabbit}. */
	public static String typeId(LivingEntity entity) {
		Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
		return id != null ? id.toString() : entity.getType().toShortString();
	}
}
