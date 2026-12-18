package dev.sinecraft.companions.core.neoforge;

import dev.sinecraft.companions.core.CompanionCore;
import net.neoforged.fml.common.Mod;

@Mod("companion_core")
public final class CompanionCoreNeoForge {
	public CompanionCoreNeoForge() {
		CompanionCore.bootstrap();
	}
}
