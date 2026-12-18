package dev.sinecraft.companions.entityai.fabric;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EntityAiFabric implements ModInitializer {
	public static final String MOD_ID = "sinecraft_entity_ai";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		EntityAgentHost.register();
		WorldMemoryService.register();
		LOGGER.info("Sinecraft Entity AI initialized (commands: /sinecraft-entity-ai gather <model>, "
				+ "attach <model>, detach, status)");
	}
}
