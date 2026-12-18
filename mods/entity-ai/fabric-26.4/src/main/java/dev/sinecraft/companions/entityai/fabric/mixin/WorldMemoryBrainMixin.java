package dev.sinecraft.companions.entityai.fabric.mixin;

import java.util.Map;
import dev.sinecraft.companions.entityai.fabric.WorldMemorySensor;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Installs the world memory sensor into every vanilla brain that gets built. The brain itself is reused and
 * extended, not replaced; the sensor only observes and records into the shared memory.
 */
@Mixin(Brain.class)
public abstract class WorldMemoryBrainMixin {

	@Shadow
	private Map<SensorType<?>, Sensor<?>> sensors;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void sitinecraft$installWorldMemorySensor(CallbackInfo callbackInfo) {
		this.sensors.put(WorldMemorySensor.TYPE, new WorldMemorySensor());
	}
}
