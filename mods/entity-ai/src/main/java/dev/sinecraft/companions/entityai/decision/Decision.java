package dev.sinecraft.companions.entityai.decision;

import dev.sinecraft.companions.entityai.memory.Goal;
import java.util.List;
import java.util.Objects;

/**
 * Result of one decision evaluation: the chosen goal, why it won, and the ranked scores of every candidate.
 */
public record Decision(Goal goal, String reason, List<GoalScore> considered) {
	public Decision {
		Objects.requireNonNull(goal, "goal");
		reason = reason == null ? "" : reason;
		considered = List.copyOf(Objects.requireNonNull(considered, "considered"));
	}
}
