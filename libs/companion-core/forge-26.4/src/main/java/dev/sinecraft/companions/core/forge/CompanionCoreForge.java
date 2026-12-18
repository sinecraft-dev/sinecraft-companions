package dev.sinecraft.companions.core.forge;

import dev.sinecraft.companions.core.CompanionCore;
import net.minecraftforge.fml.common.Mod;

@Mod("companion_core")
public final class CompanionCoreForge {
	public CompanionCoreForge() {
		CompanionCore.bootstrap();
	}
}
