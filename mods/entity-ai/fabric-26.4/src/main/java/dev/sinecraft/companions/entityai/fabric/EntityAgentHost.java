package dev.sinecraft.companions.entityai.fabric;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * Hosts one agent per entity: registers the commands, ticks every agent on the server thread, and releases an
 * agent when its entity is gone. No agent can reach the entity of another agent.
 */
public final class EntityAgentHost {
	/** Mobs are gathered from this radius around the player. */
	public static final double GATHER_RANGE = 16.0;
	private static final int MAX_STATUS_LINES = 16;
	private static final Map<UUID, EntityAgent> AGENTS = new ConcurrentHashMap<>();
	/** Living entities driven toward the player by {@code gather}, without any model call. */
	private static final Map<UUID, DirectApproach> APPROACHES = new ConcurrentHashMap<>();
	private static long hostTickSamples;
	private static long hostTickNanosTotal;
	private static long hostTickNanosMax;
	private static long hostTickNanosLast;
	private static final AtomicInteger THREAD_IDS = new AtomicInteger();
	/** One pool for every agent, so a slow model call delays only the agent that is waiting for it. */
	private static final ExecutorService MODEL_EXECUTOR = Executors.newCachedThreadPool(runnable -> {
		Thread thread = new Thread(runnable, "sinecraft-entity-ai-model-" + THREAD_IDS.incrementAndGet());
		thread.setDaemon(true);
		return thread;
	});

	private EntityAgentHost() {
	}

	/** Registers the commands and the server tick hook. Call once from the mod initializer. */
	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				registerCommands(dispatcher));
		ServerTickEvents.END_SERVER_TICK.register(EntityAgentHost::onServerTick);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> closeAll());
	}

	/** Returns how many entity agents are currently hosted. */
	public static int agentCount() {
		return AGENTS.size();
	}

	private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("sinecraft-entity-ai")
				.then(Commands.literal("attach")
						.then(Commands.argument("model", MessageArgument.message())
								.executes(EntityAgentHost::attachCommand)))
				.then(Commands.literal("gather")
						.executes(EntityAgentHost::gatherCommand)
						.then(Commands.argument("model", MessageArgument.message())
								.executes(EntityAgentHost::gatherCommand)))
				.then(Commands.literal("detach").executes(EntityAgentHost::detachCommand))
				.then(Commands.literal("status").executes(EntityAgentHost::statusCommand)));
	}

	private static int attachCommand(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = requirePlayer(source);
		if (player == null) {
			return 0;
		}
		String modelName = readModel(context, source);
		if (modelName == null) {
			return 0;
		}
		List<Mob> candidates = nearbyMobs(player, GATHER_RANGE);
		if (candidates.isEmpty()) {
			source.sendFailure(Component.literal("No mob found within 16 blocks."));
			return 0;
		}
		Mob nearest = candidates.get(0);
		EntityAgent agent = createAgent(nearest, modelService(modelName), source.getLevel().getServer().getTickCount());
		source.sendSuccess(() -> Component.literal("Sinecraft Entity AI attached one agent to "
				+ nearest.getType().toShortString() + " (session: " + agent.sessionId() + ", model: " + modelName
				+ ", endpoint: " + modelEndpoint() + ")"), true);
		return 1;
	}

	/**
	 * Gathers every non-player LivingEntity within 16 blocks and makes each one approach the player directly.
	 * No model call is made; the optional {@code model} argument is accepted and ignored for old command lines.
	 */
	private static int gatherCommand(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = requirePlayer(source);
		if (player == null) {
			return 0;
		}
		List<LivingEntity> entities = nearbyLivingEntities(player, GATHER_RANGE);
		if (entities.isEmpty()) {
			source.sendFailure(Component.literal("No living entity found within 16 blocks."));
			return 0;
		}
		for (Map.Entry<UUID, DirectApproach> entry : new ArrayList<>(APPROACHES.entrySet())) {
			DirectApproach old = entry.getValue();
			if (source.getLevel() == old.entity().level()) {
				old.stop();
				APPROACHES.remove(entry.getKey(), old);
			}
		}
		for (LivingEntity entity : entities) {
			EntityAgent existing = AGENTS.remove(entity.getUUID());
			if (existing != null) {
				existing.close();
			}
			APPROACHES.put(entity.getUUID(), new DirectApproach(entity));
		}
		hostTickSamples = 0;
		hostTickNanosTotal = 0;
		hostTickNanosMax = 0;
		hostTickNanosLast = 0;
		source.sendSuccess(() -> Component.literal("Sinecraft Entity AI direct approach: " + entities.size()
				+ " living entity(ies) within 16 blocks now walk toward you; no model call is made and "
				+ "/sinecraft-entity-ai status shows the host tick cost."), true);
		return 1;
	}

	private static EntityAgent createAgent(Mob mob, ModelService service, long gameTick) {
		EntityAgent existing = AGENTS.remove(mob.getUUID());
		if (existing != null) {
			existing.close();
		}
		EntityAgent agent = new EntityAgent(mob, service, gameTick);
		AGENTS.put(mob.getUUID(), agent);
		return agent;
	}

	private static ServerPlayer requirePlayer(CommandSourceStack source) {
		try {
			return source.getPlayerOrException();
		} catch (Exception e) {
			source.sendFailure(Component.literal("This command must be run by a player."));
			return null;
		}
	}

	private static String readModel(CommandContext<CommandSourceStack> context, CommandSourceStack source) {
		String modelName;
		try {
			modelName = MessageArgument.getMessage(context, "model").getString().trim();
		} catch (Exception e) {
			source.sendFailure(Component.literal("Invalid model name: " + e.getMessage()));
			return null;
		}
		if (modelName.isEmpty()) {
			source.sendFailure(Component.literal("Model name is required, e.g. qwen3.5:0.8b"));
			return null;
		}
		return modelName;
	}

	private static ModelService modelService(String modelName) {
		return new ModelService(modelEndpoint(), modelName, MODEL_EXECUTOR);
	}

	/** Returns the OpenAI-compatible base URL set by the {@code sinecraft.entityai.model.url} property or the
	 * {@code ENTITY_AI_MODEL_URL} variable, defaulting to a local Ollama server. */
	private static URI modelEndpoint() {
		return URI.create(System.getProperty("sinecraft.entityai.model.url",
				System.getenv().getOrDefault("ENTITY_AI_MODEL_URL", "http://127.0.0.1:11434/v1")));
	}

	/** Returns the living mobs inside the sphere of the given radius around the player, nearest first. */
	private static List<Mob> nearbyMobs(ServerPlayer player, double radius) {
		List<Mob> candidates = player.level().getEntitiesOfClass(Mob.class,
				player.getBoundingBox().inflate(radius), mob -> mob.isAlive() && !mob.isRemoved());
		double radiusSq = radius * radius;
		return candidates.stream()
				.filter(mob -> mob.distanceToSqr(player) <= radiusSq)
				.sorted(Comparator.comparingDouble(mob -> mob.distanceToSqr(player)))
				.collect(Collectors.toList());
	}

	/** Returns every non-player living entity inside the sphere of the given radius around the player. */
	private static List<LivingEntity> nearbyLivingEntities(ServerPlayer player, double radius) {
		List<LivingEntity> candidates = player.level().getEntitiesOfClass(LivingEntity.class,
				player.getBoundingBox().inflate(radius),
				entity -> !(entity instanceof Player) && entity.isAlive() && !entity.isRemoved());
		double radiusSq = radius * radius;
		return candidates.stream()
				.filter(entity -> entity.distanceToSqr(player) <= radiusSq)
				.sorted(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)))
				.collect(Collectors.toList());
	}

	private static int detachCommand(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		int removed = 0;
		for (Map.Entry<UUID, EntityAgent> entry : new ArrayList<>(AGENTS.entrySet())) {
			EntityAgent agent = entry.getValue();
			if (source.getLevel() == agent.level()) {
				agent.close();
				AGENTS.remove(entry.getKey(), agent);
				removed++;
			}
		}
		int stopped = 0;
		for (Map.Entry<UUID, DirectApproach> entry : new ArrayList<>(APPROACHES.entrySet())) {
			DirectApproach approach = entry.getValue();
			if (source.getLevel() == approach.entity().level()) {
				approach.stop();
				APPROACHES.remove(entry.getKey(), approach);
				stopped++;
			}
		}
		int count = removed;
		int approaches = stopped;
		source.sendSuccess(() -> Component.literal("Detached " + count + " Sinecraft Entity AI agent(s) and stopped "
				+ approaches + " direct approach entity(ies)."), true);
		return 1;
	}

	private static int statusCommand(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		StringBuilder text = new StringBuilder("Sinecraft Entity AI agents: ").append(AGENTS.size());
		List<EntityAgent> agents = new ArrayList<>(AGENTS.values());
		for (int i = 0; i < Math.min(MAX_STATUS_LINES, agents.size()); i++) {
			text.append('\n').append(agents.get(i).describe());
		}
		if (agents.size() > MAX_STATUS_LINES) {
			text.append("\n- and ").append(agents.size() - MAX_STATUS_LINES).append(" more");
		}
		text.append("\nDirect approach: ").append(APPROACHES.size()).append(" living entity(ies)");
		if (hostTickSamples > 0) {
			text.append(String.format("; host tick avg %.3f ms, max %.3f ms, last %.3f ms over %d tick(s)",
					hostTickNanosTotal / 1_000_000.0 / hostTickSamples, hostTickNanosMax / 1_000_000.0,
					hostTickNanosLast / 1_000_000.0, hostTickSamples));
		}
		Component message = Component.literal(text.toString());
		source.sendSuccess(() -> message, false);
		return 1;
	}

	private static void onServerTick(MinecraftServer server) {
		if (AGENTS.isEmpty() && APPROACHES.isEmpty()) {
			return;
		}
		long gameTick = server.getTickCount();
		long startNanos = System.nanoTime();
		for (Map.Entry<UUID, EntityAgent> entry : new ArrayList<>(AGENTS.entrySet())) {
			EntityAgent agent = entry.getValue();
			agent.tick(gameTick);
			if (agent.isClosed()) {
				AGENTS.remove(entry.getKey(), agent);
			}
		}
		for (Map.Entry<UUID, DirectApproach> entry : new ArrayList<>(APPROACHES.entrySet())) {
			DirectApproach approach = entry.getValue();
			if (!approach.tick(gameTick)) {
				APPROACHES.remove(entry.getKey(), approach);
			}
		}
		long elapsed = System.nanoTime() - startNanos;
		hostTickSamples++;
		hostTickNanosTotal += elapsed;
		hostTickNanosLast = elapsed;
		if (elapsed > hostTickNanosMax) {
			hostTickNanosMax = elapsed;
		}
		if (gameTick % 100 == 0) {
			EntityAiFabric.LOGGER.info("Sinecraft Entity AI host tick: {} agent(s), {} direct approach; avg {} ms, "
					+ "max {} ms", AGENTS.size(), APPROACHES.size(),
					String.format("%.3f", hostTickNanosTotal / 1_000_000.0 / hostTickSamples),
					String.format("%.3f", hostTickNanosMax / 1_000_000.0));
		}
	}

	private static void closeAll() {
		for (EntityAgent agent : AGENTS.values()) {
			agent.close();
		}
		AGENTS.clear();
		for (DirectApproach approach : APPROACHES.values()) {
			approach.stop();
		}
		APPROACHES.clear();
	}
}
