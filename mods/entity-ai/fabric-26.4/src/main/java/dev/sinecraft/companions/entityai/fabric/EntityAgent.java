package dev.sinecraft.companions.entityai.fabric;

import dev.sinecraft.companions.entityai.capability.Capability;
import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.capability.ParameterSpec;
import dev.sinecraft.companions.entityai.loop.AgentMemory;
import dev.sinecraft.companions.entityai.loop.MemoryEntry;
import dev.sinecraft.companions.entityai.model.ModelChoice;
import dev.sinecraft.companions.entityai.model.ModelRequest;
import dev.sinecraft.companions.entityai.sandbox.CapabilitySandbox;
import dev.sinecraft.companions.entityai.sandbox.ValidationResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.Collectors;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * One agent instance bound to one Minecraft entity.
 *
 * <p>The session id, capability registry, sandbox, memory, decision timing and failure count belong to this
 * agent alone; the only object shared with other agents is the {@link ModelService}. Every method except the
 * model call runs on the server thread.
 */
public final class EntityAgent {
	private static final long DECISION_INTERVAL_TICKS = 20;
	/**
	 * Rejected or failed decisions allowed in a row before the agent is released. A small local model sometimes
	 * adds an argument a tool does not have; the sandbox rejects that decision without executing anything, so the
	 * agent keeps its entity and tries again instead of being released after a few such mistakes.
	 */
	private static final int MAX_CONSECUTIVE_FAILURES = 6;
	/**
	 * Wait before retrying after the model server fails to answer. A busy local server rejects a burst of requests,
	 * so retrying at the normal interval would spend every allowed failure within a few seconds.
	 */
	private static final long[] MODEL_RETRY_DELAY_TICKS = {40L, 80L, 160L, 320L, 640L};
	/** A player farther than this is treated as absent: the agent stops approaching and waits for a new decision. */
	private static final double PLAYER_RANGE = 64.0;
	private static final double MAX_MOVE_DISTANCE = 64.0;
	/**
	 * Tools one decision request offers to the model. Every registered capability stays executable, but a request
	 * carrying the whole catalog measured about 39,000 characters and the local small model rejected it because its
	 * context is only a few thousand tokens, so the model sees just the tools the current goal needs. Set the system
	 * property {@code sinecraft.entityai.decision.tools} to a comma-separated id list, or to {@code *} for every tool.
	 */
	private static final Set<String> DECISION_TOOLS = Set.of("approach_player", "move_to", "look_at", "wait", "stop");
	/** Walking stops this far from the player; the distance is spread over slots so gathered mobs do not stack. */
	private static final double STOP_DISTANCE_MIN = 1.6;
	private static final double STOP_DISTANCE_STEP = 0.4;
	private static final int STOP_DISTANCE_SLOTS = 4;
	/** Vanilla follow goals recompute a path every ten ticks; a shorter interval wastes pathfinding on a moving target. */
	private static final int REPATH_INTERVAL_TICKS = 10;
	private static final double MOVE_SPEED = 1.1;

	private final Mob mob;
	private final String sessionId;
	private final ModelService model;
	private final CapabilityRegistry registry = new CapabilityRegistry();
	private final CapabilitySandbox sandbox;
	private final AgentMemory memory = new AgentMemory(8);
	private final double stopDistance;
	private final List<String> capabilityIds;

	private double approachRadius;

	private CompletableFuture<ModelChoice> pending;
	private long nextDecisionTick;
	private long busyUntilTick;
	private long nextPathTick;
	private long approachUntilTick;
	private long lastGameTick;
	private long decisions;
	private int consecutiveFailures;
	private int consecutiveModelFailures;
	private boolean closed;

	/**
	 * Creates the agent of one living entity.
	 *
	 * @param mob the entity this agent controls; it is the only entity the agent's capabilities touch
	 * @param model shared model service that answers this agent's decision requests
	 * @param gameTick current server tick; the first decision is staggered inside one interval so that
	 *     agents created by the same command do not all call the model on the same tick
	 */
	EntityAgent(Mob mob, ModelService model, long gameTick) {
		this.mob = mob;
		this.model = model;
		this.sessionId = "entity-" + mob.getUUID();
		this.stopDistance = STOP_DISTANCE_MIN
				+ STOP_DISTANCE_STEP * Math.floorMod(mob.getUUID().getLeastSignificantBits(), STOP_DISTANCE_SLOTS);
		this.approachRadius = stopDistance;
		this.lastGameTick = gameTick;
		this.nextDecisionTick = gameTick + Math.floorMod(mob.getUUID().getMostSignificantBits(), DECISION_INTERVAL_TICKS);
		DemoCapabilityCatalog catalog = new DemoCapabilityCatalog(registry, new DemoCapabilityCatalog.Context() {
			@Override
			public List<Mob> mobs() {
				return List.of(mob);
			}

			@Override
			public Mob anchor() {
				return mob;
			}

			@Override
			public long gameTick() {
				return lastGameTick;
			}

			@Override
			public void followNearestPlayer(double radius, int seconds) {
				startApproach(radius, seconds);
			}

			@Override
			public void holdFor(long ticks) {
				busyUntilTick = Math.max(busyUntilTick, lastGameTick + ticks);
			}
		});
		catalog.registerAll();
		this.capabilityIds = catalog.ids();
		this.sandbox = new CapabilitySandbox(registry, Set.copyOf(capabilityIds));
	}

	private void startApproach(double radius, int seconds) {
		approachRadius = Math.max(0.8, radius);
		approachUntilTick = lastGameTick + seconds * 20L;
		nextPathTick = 0;
	}

	/** Returns the UUID of the entity this agent controls; it is also the key of the agent in the host. */
	UUID entityId() {
		return mob.getUUID();
	}

	/** Returns the level of the entity this agent controls. */
	net.minecraft.server.level.ServerLevel level() {
		return (ServerLevel) mob.level();
	}

	/** Returns the session id of this agent, unique for the lifetime of the entity. */
	String sessionId() {
		return sessionId;
	}

	/** Returns one status line for the {@code status} command. */
	String describe() {
		String state = closed ? "closed"
				: approachUntilTick > lastGameTick ? "approaching"
				: pending != null ? "waiting for model"
				: consecutiveModelFailures > 0 ? "waiting to retry model" : "idle";
		return "- " + mob.getType().toShortString() + " session=" + sessionId + " state=" + state
				+ " decisions=" + decisions;
	}

	/** Advances this agent by one server tick: releases it when the entity is gone, else approaches or decides. */
	void tick(long gameTick) {
		if (closed) {
			return;
		}
		lastGameTick = gameTick;
		if (mob.isRemoved() || !mob.isAlive()) {
			close();
			return;
		}
		if (approachUntilTick > gameTick) {
			Player player = nearestPlayer();
			if (player == null) {
				endApproach(true);
			} else {
				approach(player, gameTick);
				return;
			}
		} else if (approachUntilTick != 0) {
			endApproach(false);
		}
		if (pending != null) {
			if (pending.isDone()) {
				applyPending(gameTick);
			}
			return;
		}
		if (gameTick >= nextDecisionTick && gameTick >= busyUntilTick) {
			startDecision(gameTick);
		}
	}

	/** Releases the entity: cancels the pending model request and stops the navigation this agent started. */
	void close() {
		if (closed) {
			return;
		}
		closed = true;
		if (pending != null) {
			pending.cancel(true);
			pending = null;
		}
		if (mob.isAlive() && !mob.isRemoved()) {
			mob.getNavigation().stop();
		}
	}

	boolean isClosed() {
		return closed;
	}

		private void approach(Player player, long gameTick) {
		if (mob.distanceToSqr(player) <= approachRadius * approachRadius) {
			if (!mob.getNavigation().isDone()) {
				mob.getNavigation().stop();
			}
		} else if (gameTick >= nextPathTick) {
			mob.getNavigation().moveTo(player.getX(), player.getY(), player.getZ(), MOVE_SPEED);
			nextPathTick = gameTick + REPATH_INTERVAL_TICKS;
		}
		mob.getLookControl().setLookAt(player.getX(), player.getY() + 1.2, player.getZ());
	}

	private void endApproach(boolean playerLost) {
		approachUntilTick = 0;
		nextDecisionTick = lastGameTick;
		if (playerLost && !mob.getNavigation().isDone()) {
			mob.getNavigation().stop();
		}
	}

	private void startDecision(long gameTick) {
		List<CapabilityDescriptor> offered = decisionDescriptors();
		ModelRequest request = new ModelRequest(observation(gameTick, offered), offered, memory.describeRecent());
		pending = model.decide(request);
	}

	/** Returns the tools one decision request offers: the decision set, or every registered capability for
	 * {@code sinecraft.entityai.decision.tools=*}. */
	private List<CapabilityDescriptor> decisionDescriptors() {
		String setting = System.getProperty("sinecraft.entityai.decision.tools", "").trim();
		if ("*".equals(setting)) {
			return registry.descriptors();
		}
		Set<String> ids = setting.isEmpty() ? DECISION_TOOLS
				: Arrays.stream(setting.split(",")).map(String::trim).collect(Collectors.toSet());
		List<CapabilityDescriptor> offered = new ArrayList<>();
		for (String id : ids) {
			registry.find(id).ifPresent(capability -> offered.add(capability.descriptor()));
		}
		return offered;
	}

	private void applyPending(long gameTick) {
		CompletableFuture<ModelChoice> completed = pending;
		pending = null;
		decisions++;
		nextDecisionTick = gameTick + DECISION_INTERVAL_TICKS;
		try {
			apply(completed.join(), gameTick);
		} catch (CompletionException e) {
			Throwable cause = e.getCause() == null ? e : e.getCause();
			recordModelFailure(gameTick, "model request failed: " + cause.getMessage());
		}
	}
	private void apply(ModelChoice choice, long gameTick) {
		consecutiveModelFailures = 0;
		if (choice == null || choice.capabilityId() == null) {
			recordAndFail(gameTick, "model", Map.of(), CapabilityResult.Status.REJECTED,
					"model returned no capability");
			return;
		}
		ValidationResult validation = sandbox.validate(choice.capabilityId(), choice.arguments());
		if (!validation.accepted()) {
			recordAndFail(gameTick, choice.capabilityId(), choice.arguments(),
					CapabilityResult.Status.REJECTED, validation.reason());
			return;
		}
		CapabilityResult result;
		try {
			result = validation.capability().execute(validation.arguments());
			if (result == null) {
				result = CapabilityResult.failed("capability returned null");
			}
		} catch (RuntimeException e) {
			result = CapabilityResult.failed("capability threw " + e.getClass().getSimpleName() + ": "
					+ e.getMessage());
		}
		memory.record(new MemoryEntry(gameTick, choice.capabilityId(), validation.arguments(), result.status(),
				result.detail()));
		if (result.status() == CapabilityResult.Status.OK) {
			consecutiveFailures = 0;
			return;
		}
		if (result.status() == CapabilityResult.Status.STOP) {
			close();
			return;
		}
		fail(result.detail());
	}

	private void recordAndFail(long gameTick, String capabilityId, Map<String, Object> arguments,
			CapabilityResult.Status status, String detail) {
		memory.record(new MemoryEntry(gameTick, capabilityId, arguments, status, detail));
		fail(detail);
	}

	/** Records a failure of the model server itself and schedules the next attempt with a growing delay. */
	private void recordModelFailure(long gameTick, String detail) {
		memory.record(new MemoryEntry(gameTick, "model", Map.of(), CapabilityResult.Status.FAILED, detail));
		EntityAiFabric.LOGGER.warn("Sinecraft Entity AI decision failed for {}: {}", sessionId, detail);
		consecutiveModelFailures++;
		if (consecutiveModelFailures > MODEL_RETRY_DELAY_TICKS.length) {
			close();
			return;
		}
		nextDecisionTick = gameTick + MODEL_RETRY_DELAY_TICKS[consecutiveModelFailures - 1];
	}

	private void fail(String detail) {
		consecutiveFailures++;
		EntityAiFabric.LOGGER.warn("Sinecraft Entity AI decision failed for {}: {}", sessionId, detail);
		if (consecutiveFailures >= MAX_CONSECUTIVE_FAILURES) {
			close();
		}
	}

	private String observation(long gameTick, List<CapabilityDescriptor> offered) {
		StringBuilder out = new StringBuilder();
		out.append("You are the agent of exactly one Minecraft entity; your decisions move only this entity.\n");
		out.append("Session: ").append(sessionId).append('\n');
		out.append("Entity: ").append(mob.getType().toShortString()).append('\n');
		out.append(String.format("Position: (%.1f, %.1f, %.1f)%n", mob.getX(), mob.getY(), mob.getZ()));
		out.append(String.format("Health: %.1f / %.1f%n", mob.getHealth(), mob.getMaxHealth()));
		out.append("Game tick: ").append(gameTick).append('\n');
		Player nearest = nearestPlayer();
		if (nearest != null) {
			out.append(String.format("Nearest player: %s at (%.1f, %.1f, %.1f), %.1f blocks away%n",
					nearest.getName().getString(), nearest.getX(), nearest.getY(), nearest.getZ(),
					Math.sqrt(mob.distanceToSqr(nearest))));
			out.append("Goal: walk toward this player and stay close.\n");
			out.append("Call approach_player to walk to the player and keep approaching for a while. "
					+ "While approaching, the decision loop stays idle and resumes when it ends; "
					+ "call it again to stay close.\n");
		} else {
			out.append("Nearest player: none within ").append((int) PLAYER_RANGE).append(" blocks\n");
			out.append("Goal: approach the nearest player, but no player is nearby right now; you may wait or stop.\n");
		}
		out.append("This entity has ").append(capabilityIds.size()).append(" registered tools (movement, group and "
				+ "formation, self state, inspection, combat and world interaction). Tools offered in this decision: ")
				.append(offered.stream().map(CapabilityDescriptor::id).collect(Collectors.joining(", ")))
				.append(". Pick the single most useful tool for the goal.\n");
		return out.toString();
	}

	private Player nearestPlayer() {
		List<Player> players = mob.level().getEntitiesOfClass(Player.class,
				mob.getBoundingBox().inflate(PLAYER_RANGE), player -> player.isAlive() && !player.isSpectator());
		return players.stream()
				.min(Comparator.comparingDouble(player -> player.distanceToSqr(mob)))
				.orElse(null);
	}
}
