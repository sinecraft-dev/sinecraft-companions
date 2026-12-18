package dev.sinecraft.companions.entityai.memory;

import java.util.UUID;

/** Write side of one entity's memory; the memory system applies dedup, expiry and bounded eviction here. */
public interface MemoryWriter {
	void perceive(Percept percept);

	void setRelation(UUID targetId, double score);

	void forgetRelation(UUID targetId);

	void saveGoal(Goal goal);

	void removeGoal(String goalId);

	void setActiveGoal(String goalId);

	void updatePhysical(PhysicalState state);

	void updateMental(MentalState state);

	void recordOutcome(ActionOutcome outcome);

	void expire(long tick);
}
