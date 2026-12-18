package dev.sinecraft.companions.entityai.forge;

import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("sinecraft_entity_ai")
public final class EntityAiForge {
	private static final Logger LOGGER = LoggerFactory.getLogger("sinecraft-entity-ai");

	public EntityAiForge() {
		LOGGER.info("Sinecraft Entity AI initialized");
	}
}
