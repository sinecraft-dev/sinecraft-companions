package dev.sinecraft.companions.core.fabric;

import dev.sinecraft.companions.core.CompanionCore;
import net.fabricmc.api.ModInitializer;

public final class CompanionCoreFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		CompanionCore.bootstrap();
	}
}
