package dev.sinecraft.companions.entityai.fabric;

import dev.sinecraft.companions.entityai.worldmemory.WorldMemory;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.player.Player;

/**
 * Brain sensor that records its own entity into the shared world memory. The sensor only observes; it
 * writes no goal and makes no decision. The sampling interval comes from the world memory configuration
 * and is an example value pending C-005.
 */
public final class WorldMemorySensor extends Sensor<LivingEntity> {

	/** Map key installed into the vanilla brain sensor map; it is not registered in the sensor registry. */
	public static final SensorType<WorldMemorySensor> TYPE = new SensorType<>(WorldMemorySensor::new);

	private long lastRecordedTick = Long.MIN_VALUE;

	public WorldMemorySensor() {
		super(20);
	}

	@Override
	protected void doTick(final ServerLevel level, final LivingEntity entity) {
		if (entity instanceof Player) {
			return;
		}
		if (entity.isRemoved() || !entity.isAlive()) {
			return;
		}
		final long tick = level.getGameTime();
		final long interval = WorldMemoryService.memory().sampleIntervalTicks();
		if (this.lastRecordedTick != Long.MIN_VALUE && tick - this.lastRecordedTick < interval) {
			return;
		}
		this.lastRecordedTick = tick;
		final WorldMemory.EntityId id = WorldMemoryAdapter.toEntityId(entity.getUUID());
		final String type = WorldMemoryAdapter.typeId(entity);
		final WorldMemory.Vec3d pos = new WorldMemory.Vec3d(entity.getX(), entity.getY(), entity.getZ());
		WorldMemoryService.memory().record(id, type, tick, pos);
	}

	@Override
	public Set<MemoryModuleType<?>> requires() {
		return Set.of();
	}
}
