package dev.sinecraft.companions.entityai.fabric;

import dev.sinecraft.companions.entityai.worldmemory.WorldMemory;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;

/**
 * Holds the shared, read-only world memory for the running server. The memory itself makes no decision and
 * defines no goal; this service only owns the instance, prunes expired records, and forgets entities that
 * leave the level.
 *
 * <p>Scope: one instance per server. This matches {@link EntityAgentHost}, whose agent map is also a single
 * static per-server map rather than one map per level.
 */
public final class WorldMemoryService {

	private static WorldMemory memory;

	private WorldMemoryService() {
	}

	/** Returns the shared memory for the running server, creating it on first use. */
	public static synchronized WorldMemory memory() {
		if (memory == null) {
			memory = new WorldMemory();
		}
		return memory;
	}

	/** Registers the expire and forget hooks. Call once from the mod initializer. */
	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(WorldMemoryService::onServerTick);
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> forget(entity));
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> memory = null);
	}

	private static void onServerTick(MinecraftServer server) {
		expire(server.getTickCount());
	}

	private static synchronized void expire(long nowTick) {
		if (memory != null) {
			memory.expire(nowTick);
		}
	}

	private static synchronized void forget(Entity entity) {
		if (memory != null) {
			memory.removeEntity(WorldMemoryAdapter.toEntityId(entity.getUUID()));
		}
	}
}
