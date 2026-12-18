package dev.sinecraft.companions.entityai.memory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Read side of one entity's memory; decision making reads only this side. */
public interface MemoryView {
	PhysicalState physical();

	MentalState mental();

	Optional<Double> relation(UUID targetId);

	Optional<Goal> goal(String goalId);

	List<Goal> activeGoals(long tick);

	Optional<Goal> activeGoal(long tick);

	List<Percept> percepts(long tick);

	Optional<Percept> percept(String id);

	List<ActionOutcome> recentOutcomes();
}
