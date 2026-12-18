package dev.sinecraft.companions.entityai.decision;

import dev.sinecraft.companions.entityai.knowledge.KnowledgeBase;
import dev.sinecraft.companions.entityai.knowledge.Relation;
import dev.sinecraft.companions.entityai.memory.Goal;
import dev.sinecraft.companions.entityai.memory.MemoryView;
import dev.sinecraft.companions.entityai.orchestration.Priority;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Pure-code decision engine: reads knowledge and memory, scores goal candidates factor by factor and selects one.
 *
 * <p>Hard suppression is applied first. Danger above the tolerated limit produces an emergency escape goal that
 * outranks every candidate. Otherwise candidates are ordered lexicographically by priority, species affinity,
 * local relation score, aggro band and lower cost; factors are never summed, so one factor cannot compensate for
 * another. The engine only returns a decision; writing the goal to memory is the memory system's job.
 */
public final class DecisionEngine {
	private static final double AFFINITY_POSITIVE = 1.0;
	private static final double AFFINITY_NEUTRAL = 0.0;
	private static final double AFFINITY_NEGATIVE = -1.0;

	private final KnowledgeBase knowledge;
	private final DecisionConfig config;

	public DecisionEngine(KnowledgeBase knowledge, DecisionConfig config) {
		this.knowledge = Objects.requireNonNull(knowledge, "knowledge");
		this.config = Objects.requireNonNull(config, "config");
	}

	public DecisionConfig config() {
		return config;
	}

	/**
	 * Evaluates candidates for one entity at one tick.
	 *
	 * @param selfSpeciesId species of the deciding entity
	 * @param memory read view of the deciding entity's memory
	 * @param danger current danger value supplied by the world query or core danger evaluation
	 * @param tick current game tick
	 * @param candidates goal candidates offered by gameplay code
	 * @return the chosen decision, or empty when no candidate survives suppression
	 */
	public Optional<Decision> decide(String selfSpeciesId, MemoryView memory, double danger, long tick,
			List<GoalCandidate> candidates) {
		Objects.requireNonNull(memory, "memory");
		Objects.requireNonNull(candidates, "candidates");
		double tolerated = config.toleratedDanger(memory.mental());
		if (danger > tolerated) {
			Goal escape = new Goal(config.escapeGoalType() + ":escape", config.escapeGoalType(), null, null, danger,
					Priority.EMERGENCY, tick, 0);
			return Optional.of(new Decision(escape,
					"danger " + danger + " exceeds tolerated " + tolerated, List.of()));
		}

		List<GoalScore> scores = new ArrayList<>(candidates.size());
		for (GoalCandidate candidate : candidates) {
			Relation relation = knowledge.relation(selfSpeciesId, candidate.targetSpeciesId());
			double affinity = switch (relation) {
				case PREY, HOSTILE -> AFFINITY_POSITIVE;
				case FRIENDLY -> AFFINITY_NEGATIVE;
				case NEUTRAL -> AFFINITY_NEUTRAL;
			};
			double localRelation = memory.relation(candidate.targetId()).orElse(0.0);
			double aggroBand = candidate.aggro() >= config.aggroThreshold() ? candidate.aggro() : 0.0;
			scores.add(new GoalScore(candidate, affinity, localRelation, aggroBand, candidate.suppressed(),
					candidate.suppressionReason()));
		}

		List<GoalScore> ranked = new ArrayList<>(scores.size());
		for (GoalScore score : scores) {
			if (!score.suppressed()) {
				ranked.add(score);
			}
		}
		if (ranked.isEmpty()) {
			return Optional.empty();
		}
		ranked.sort(Comparator
				.comparingInt((GoalScore score) -> score.candidate().priority().ordinal())
				.thenComparingDouble(GoalScore::affinity)
				.thenComparingDouble(GoalScore::localRelation)
				.thenComparingDouble(GoalScore::aggroBand)
				.thenComparingDouble(score -> -score.candidate().cost())
				.reversed());

		GoalScore best = ranked.get(0);
		GoalCandidate chosen = best.candidate();
		String id = chosen.type() + ":" + (chosen.targetId() == null ? "-" : chosen.targetId());
		Goal goal = new Goal(id, chosen.type(), chosen.targetId(), chosen.targetSpeciesId(), best.affinity(),
				chosen.priority(), tick, 0);
		return Optional.of(new Decision(goal, describe(best), ranked));
	}

	private static String describe(GoalScore score) {
		GoalCandidate candidate = score.candidate();
		return "selected " + candidate.type() + " priority=" + candidate.priority()
				+ " affinity=" + score.affinity() + " localRelation=" + score.localRelation()
				+ " aggroBand=" + score.aggroBand() + " cost=" + candidate.cost();
	}
}
