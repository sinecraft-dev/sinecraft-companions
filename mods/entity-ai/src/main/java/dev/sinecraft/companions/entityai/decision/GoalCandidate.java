package dev.sinecraft.companions.entityai.decision;

import dev.sinecraft.companions.entityai.orchestration.Priority;
import java.util.Objects;
import java.util.UUID;

/**
 * One goal the decision engine may choose. The type is an open identifier owned by gameplay code; the engine
 * only reads the relation to the target species and the local factors, never the type itself.
 */
public record GoalCandidate(String type, UUID targetId, String targetSpeciesId, Priority priority, double aggro,
		double cost, boolean suppressed, String suppressionReason) {
	public GoalCandidate {
		if (type == null || type.isBlank()) {
			throw new IllegalArgumentException("goal type is required");
		}
		Objects.requireNonNull(priority, "priority");
		if (!Double.isFinite(aggro)) {
			throw new IllegalArgumentException("aggro must be finite");
		}
		if (!Double.isFinite(cost) || cost < 0) {
			throw new IllegalArgumentException("cost must be finite and >= 0");
		}
		suppressionReason = suppressionReason == null ? "" : suppressionReason;
	}

	public static GoalCandidate of(String type, UUID targetId, String targetSpeciesId, Priority priority) {
		return new GoalCandidate(type, targetId, targetSpeciesId, priority, 0, 0, false, "");
	}

	public GoalCandidate withAggro(double value) {
		return new GoalCandidate(type, targetId, targetSpeciesId, priority, value, cost, suppressed, suppressionReason);
	}

	public GoalCandidate withCost(double value) {
		return new GoalCandidate(type, targetId, targetSpeciesId, priority, aggro, value, suppressed,
				suppressionReason);
	}

	public GoalCandidate suppressed(String reason) {
		return new GoalCandidate(type, targetId, targetSpeciesId, priority, aggro, cost, true, reason);
	}
}
