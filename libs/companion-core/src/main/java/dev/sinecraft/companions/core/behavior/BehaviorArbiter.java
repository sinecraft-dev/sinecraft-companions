package dev.sinecraft.companions.core.behavior;

import dev.sinecraft.companions.core.CompanionKey;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Per-companion arbitration state machine deciding which behavior drives a companion each tick.
 * <p>
 * Rules, in order:
 * <ol>
 *   <li>Behaviors that return no request do not compete. Behaviors on cooldown do not compete
 *       unless they are the active behavior.</li>
 *   <li>The highest {@link BehaviorRequest#priority()} requester wins. Ties keep the currently
 *       active behavior; otherwise the earliest registered behavior wins.</li>
 *   <li>An active behavior that stops requesting is released with
 *       {@link ReleaseReason#COMPLETED}; another requester may acquire control on the same tick.</li>
 *   <li>An active behavior is only preempted by a strictly higher priority behavior, and not
 *       before its {@link CompanionBehavior#minHoldTicks()} have elapsed.</li>
 *   <li>When released, a behavior's {@link CompanionBehavior#cooldownTicks()} starts before it may
 *       compete again.</li>
 * </ol>
 * The arbiter only makes decisions; {@link CompanionEngine} invokes the behavior callbacks.
 */
public final class BehaviorArbiter {
	private final Map<UUID, CompanionState> states = new HashMap<>();

	public BehaviorDecision tick(BehaviorContext context, List<CompanionBehavior> behaviors) {
		Objects.requireNonNull(context, "context");
		Objects.requireNonNull(behaviors, "behaviors");
		UUID companionId = context.companion().id();
		long gameTime = context.gameTime();
		CompanionState state = states.computeIfAbsent(companionId, ignored -> new CompanionState());

		CompanionBehavior current = state.activeId == null ? null : find(behaviors, state.activeId);
		if (current == null) {
			state.activeId = null;
		}

		BehaviorRequest currentRequest = null;
		CompanionBehavior best = null;
		BehaviorRequest bestRequest = null;
		for (CompanionBehavior behavior : behaviors) {
			if (behavior == null) {
				continue;
			}
			Optional<BehaviorRequest> request = behavior.request(context);
			if (request.isEmpty()) {
				continue;
			}
			if (current != null && current.id().equals(behavior.id())) {
				currentRequest = request.get();
				continue;
			}
			if (isOnCooldown(state, behavior.id(), gameTime)) {
				continue;
			}
			if (best == null || request.get().priority() > bestRequest.priority()) {
				best = behavior;
				bestRequest = request.get();
			}
		}

		if (current != null) {
			if (currentRequest != null) {
				boolean preempted = best != null
						&& bestRequest.priority() > currentRequest.priority()
						&& gameTime - state.acquiredAt >= Math.max(0, current.minHoldTicks());
				if (preempted) {
					release(state, current, gameTime);
					acquire(state, best, gameTime);
					return new BehaviorDecision(companionId, gameTime, Transition.SWITCHED,
							Optional.of(best), Optional.of(current), Optional.of(ReleaseReason.PREEMPTED));
				}
				return new BehaviorDecision(companionId, gameTime, Transition.KEPT,
						Optional.of(current), Optional.empty(), Optional.empty());
			}
			release(state, current, gameTime);
			if (best != null) {
				acquire(state, best, gameTime);
				return new BehaviorDecision(companionId, gameTime, Transition.SWITCHED,
						Optional.of(best), Optional.of(current), Optional.of(ReleaseReason.COMPLETED));
			}
			return new BehaviorDecision(companionId, gameTime, Transition.RELEASED,
					Optional.empty(), Optional.of(current), Optional.of(ReleaseReason.COMPLETED));
		}

		if (best != null) {
			acquire(state, best, gameTime);
			return new BehaviorDecision(companionId, gameTime, Transition.ACQUIRED,
					Optional.of(best), Optional.empty(), Optional.empty());
		}
		return new BehaviorDecision(companionId, gameTime, Transition.NONE,
				Optional.empty(), Optional.empty(), Optional.empty());
	}

	public Optional<CompanionKey> activeBehavior(UUID companionId) {
		Objects.requireNonNull(companionId, "companionId");
		CompanionState state = states.get(companionId);
		return state == null ? Optional.empty() : Optional.ofNullable(state.activeId);
	}

	/** Forgets all arbitration state for a companion (for example when it dies or unloads). */
	public void remove(UUID companionId) {
		states.remove(companionId);
	}

	public void clear() {
		states.clear();
	}

	private static CompanionBehavior find(List<CompanionBehavior> behaviors, CompanionKey id) {
		for (CompanionBehavior behavior : behaviors) {
			if (behavior != null && id.equals(behavior.id())) {
				return behavior;
			}
		}
		return null;
	}

	private static boolean isOnCooldown(CompanionState state, CompanionKey behaviorId, long gameTime) {
		Long readyAt = state.readyAt.get(behaviorId);
		return readyAt != null && gameTime < readyAt;
	}

	private static void acquire(CompanionState state, CompanionBehavior behavior, long gameTime) {
		state.activeId = behavior.id();
		state.acquiredAt = gameTime;
	}

	private static void release(CompanionState state, CompanionBehavior behavior, long gameTime) {
		state.activeId = null;
		state.acquiredAt = 0L;
		int cooldown = Math.max(0, behavior.cooldownTicks());
		if (cooldown > 0) {
			state.readyAt.put(behavior.id(), gameTime + cooldown);
		} else {
			state.readyAt.remove(behavior.id());
		}
	}

	private static final class CompanionState {
		private CompanionKey activeId;
		private long acquiredAt;
		private final Map<CompanionKey, Long> readyAt = new HashMap<>();
	}
}
