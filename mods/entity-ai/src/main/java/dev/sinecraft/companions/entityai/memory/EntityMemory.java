package dev.sinecraft.companions.entityai.memory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Structured memory of one entity: bounded short-term percepts with TTL, bounded per-target relation pairs,
 * long-term goals, mid-term physical and mental state, and a bounded ring of action outcomes. Percepts and
 * relations are deduplicated by key, and the oldest entry is evicted when a bound is reached.
 */
public final class EntityMemory implements MemoryView, MemoryWriter {
	private final int maxPercepts;
	private final int maxRelations;
	private final int maxOutcomes;
	private final Map<String, Percept> percepts = new LinkedHashMap<>(16, 0.75f, true);
	private final Map<UUID, Double> relations = new LinkedHashMap<>(16, 0.75f, true);
	private final Map<String, Goal> goals = new LinkedHashMap<>();
	private final Deque<ActionOutcome> outcomes = new ArrayDeque<>();
	private String activeGoalId;
	private PhysicalState physical = new PhysicalState(0, 0, 0, 0, 0, "standing");
	private MentalState mental = MentalState.neutral();

	public EntityMemory() {
		this(64, 32, 16);
	}

	public EntityMemory(int maxPercepts, int maxRelations, int maxOutcomes) {
		if (maxPercepts < 1 || maxRelations < 1 || maxOutcomes < 1) {
			throw new IllegalArgumentException("memory bounds must be >= 1");
		}
		this.maxPercepts = maxPercepts;
		this.maxRelations = maxRelations;
		this.maxOutcomes = maxOutcomes;
	}

	@Override
	public synchronized void perceive(Percept percept) {
		Objects.requireNonNull(percept, "percept");
		percepts.put(percept.id(), percept);
		evictEldest(percepts, maxPercepts);
	}

	@Override
	public synchronized void setRelation(UUID targetId, double score) {
		Objects.requireNonNull(targetId, "targetId");
		if (!Double.isFinite(score)) {
			throw new IllegalArgumentException("relation score must be finite");
		}
		relations.put(targetId, score);
		evictEldest(relations, maxRelations);
	}

	@Override
	public synchronized void forgetRelation(UUID targetId) {
		relations.remove(targetId);
	}

	@Override
	public synchronized void saveGoal(Goal goal) {
		Objects.requireNonNull(goal, "goal");
		goals.put(goal.id(), goal);
	}

	@Override
	public synchronized void removeGoal(String goalId) {
		goals.remove(goalId);
		if (goalId != null && goalId.equals(activeGoalId)) {
			activeGoalId = null;
		}
	}

	@Override
	public synchronized void setActiveGoal(String goalId) {
		if (goalId == null) {
			activeGoalId = null;
			return;
		}
		if (!goals.containsKey(goalId)) {
			throw new IllegalArgumentException("unknown goal: " + goalId);
		}
		activeGoalId = goalId;
	}

	@Override
	public synchronized void updatePhysical(PhysicalState state) {
		physical = Objects.requireNonNull(state, "state");
	}

	@Override
	public synchronized void updateMental(MentalState state) {
		mental = Objects.requireNonNull(state, "state");
	}

	@Override
	public synchronized void recordOutcome(ActionOutcome outcome) {
		Objects.requireNonNull(outcome, "outcome");
		outcomes.addLast(outcome);
		while (outcomes.size() > maxOutcomes) {
			outcomes.removeFirst();
		}
	}

	@Override
	public synchronized void expire(long tick) {
		percepts.values().removeIf(percept -> percept.expired(tick));
		List<String> expiredGoals = new ArrayList<>();
		for (Goal goal : goals.values()) {
			if (goal.expired(tick)) {
				expiredGoals.add(goal.id());
			}
		}
		for (String goalId : expiredGoals) {
			removeGoal(goalId);
		}
	}

	@Override
	public synchronized PhysicalState physical() {
		return physical;
	}

	@Override
	public synchronized MentalState mental() {
		return mental;
	}

	@Override
	public synchronized Optional<Double> relation(UUID targetId) {
		return targetId == null ? Optional.empty() : Optional.ofNullable(relations.get(targetId));
	}

	@Override
	public synchronized Optional<Goal> goal(String goalId) {
		return goalId == null ? Optional.empty() : Optional.ofNullable(goals.get(goalId));
	}

	@Override
	public synchronized List<Goal> activeGoals(long tick) {
		List<Goal> active = new ArrayList<>();
		for (Goal goal : goals.values()) {
			if (!goal.expired(tick)) {
				active.add(goal);
			}
		}
		return List.copyOf(active);
	}

	@Override
	public synchronized Optional<Goal> activeGoal(long tick) {
		if (activeGoalId == null) {
			return Optional.empty();
		}
		Goal goal = goals.get(activeGoalId);
		return goal == null || goal.expired(tick) ? Optional.empty() : Optional.of(goal);
	}

	@Override
	public synchronized List<Percept> percepts(long tick) {
		List<Percept> live = new ArrayList<>();
		for (Percept percept : percepts.values()) {
			if (!percept.expired(tick)) {
				live.add(percept);
			}
		}
		return List.copyOf(live);
	}

	@Override
	public synchronized Optional<Percept> percept(String id) {
		if (id == null) {
			return Optional.empty();
		}
		Percept percept = percepts.get(id);
		return Optional.ofNullable(percept);
	}

	@Override
	public synchronized List<ActionOutcome> recentOutcomes() {
		return List.copyOf(outcomes);
	}

	/** Returns the number of stored relation pairs, including ones that have not been expired yet. */
	public synchronized int relationCount() {
		return relations.size();
	}

	private static <K, V> void evictEldest(Map<K, V> map, int bound) {
		while (map.size() > bound) {
			K eldest = map.keySet().iterator().next();
			map.remove(eldest);
		}
	}
}
