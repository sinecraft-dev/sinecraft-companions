package dev.sinecraft.companions.entityai.neoforge;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("sinecraft_entity_ai")
public final class EntityAiNeoForge {
	private static final Logger LOGGER = LoggerFactory.getLogger("sinecraft-entity-ai");

	public EntityAiNeoForge() {
		LOGGER.info("Sinecraft Entity AI initialized");
	}
}
