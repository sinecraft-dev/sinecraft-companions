package dev.sinecraft.companions.entityai.decision;

/** Factor breakdown of one candidate; factors stay separate and are never summed into one number. */
public record GoalScore(GoalCandidate candidate, double affinity, double localRelation, double aggroBand,
		boolean suppressed, String suppressionReason) {
	public GoalScore {
		suppressionReason = suppressionReason == null ? "" : suppressionReason;
	}
}
