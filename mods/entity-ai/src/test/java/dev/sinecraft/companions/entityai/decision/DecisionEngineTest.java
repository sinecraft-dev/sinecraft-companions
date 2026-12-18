package dev.sinecraft.companions.entityai.decision;

import dev.sinecraft.companions.entityai.knowledge.KnowledgeBase;
import dev.sinecraft.companions.entityai.knowledge.SpeciesTemplate;
import dev.sinecraft.companions.entityai.memory.EntityMemory;
import dev.sinecraft.companions.entityai.memory.Goal;
import dev.sinecraft.companions.entityai.memory.MentalState;
import dev.sinecraft.companions.entityai.memory.PhysicalState;
import dev.sinecraft.companions.entityai.orchestration.Priority;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DecisionEngineTest {
	private static final String WOLF = "minecraft:wolf";
	private static final UUID RABBIT_A = UUID.fromString("00000000-0000-0000-0000-000000000011");
	private static final UUID RABBIT_B = UUID.fromString("00000000-0000-0000-0000-000000000012");
	private static final UUID ZOMBIE = UUID.fromString("00000000-0000-0000-0000-000000000013");
	private static final UUID SKELETON = UUID.fromString("00000000-0000-0000-0000-000000000014");
	private static final UUID SHEEP = UUID.fromString("00000000-0000-0000-0000-000000000015");
	private static final UUID HUSK = UUID.fromString("00000000-0000-0000-0000-000000000016");

	private final KnowledgeBase knowledge = KnowledgeBase.empty().apply(new KnowledgeBase.KnowledgeUpdate(
			SpeciesTemplate.builder(WOLF)
					.prey("minecraft:rabbit")
					.hostile("minecraft:skeleton")
					.friendly("minecraft:sheep")
					.build(),
			0, "player"));

	private final DecisionConfig config = new DecisionConfig(0.4, 0.3, 0.5, 0.5, 0.5, "safety_escape");

	private final DecisionEngine engine = new DecisionEngine(knowledge, config);

	private static GoalCandidate attack(UUID targetId, String species, Priority priority) {
		return GoalCandidate.of("attack", targetId, species, priority);
	}

	@Test
	void hardSuppressionRemovesCandidateBeforeScoring() {
		EntityMemory memory = new EntityMemory();
		memory.updatePhysical(PhysicalState.full(20));
		GoalCandidate suppressed = attack(RABBIT_A, "minecraft:rabbit", Priority.NORMAL).suppressed("owner order");
		GoalCandidate allowed = attack(SKELETON, "minecraft:skeleton", Priority.NORMAL);

		Decision decision = engine.decide(WOLF, memory, 0.1, 10, List.of(suppressed, allowed)).orElseThrow();

		assertEquals(SKELETON, decision.goal().targetId());
		assertEquals("attack", decision.goal().type());
		assertEquals(Priority.NORMAL, decision.goal().priority());
	}

	@Test
	void returnsEmptyWhenEveryCandidateIsSuppressed() {
		EntityMemory memory = new EntityMemory();
		GoalCandidate suppressed = attack(RABBIT_A, "minecraft:rabbit", Priority.NORMAL).suppressed("not authorized");

		assertTrue(engine.decide(WOLF, memory, 0.1, 10, List.of(suppressed)).isEmpty());
	}

	@Test
	void dangerAboveToleranceForcesEmergencyEscapeOverLockedGoal() {
		EntityMemory memory = new EntityMemory();
		memory.updatePhysical(PhysicalState.full(20));
		GoalCandidate locked = attack(SKELETON, "minecraft:skeleton", Priority.LOCKED);

		Decision decision = engine.decide(WOLF, memory, 0.5, 10, List.of(locked)).orElseThrow();

		assertEquals("safety_escape", decision.goal().type());
		assertEquals(Priority.EMERGENCY, decision.goal().priority());
		assertTrue(decision.reason().contains("danger"));
	}

	@Test
	void devotionWidensDangerToleranceOnlyWhenTamenessReachesObedience() {
		EntityMemory memory = new EntityMemory();
		memory.updatePhysical(PhysicalState.full(20));
		GoalCandidate locked = attack(SKELETON, "minecraft:skeleton", Priority.LOCKED);

		memory.updateMental(new MentalState(0.9, 0.9, 0));
		Decision tolerated = engine.decide(WOLF, memory, 0.65, 10, List.of(locked)).orElseThrow();
		assertEquals("attack", tolerated.goal().type());

		memory.updateMental(new MentalState(0.9, 0.2, 0));
		Decision escape = engine.decide(WOLF, memory, 0.65, 10, List.of(locked)).orElseThrow();
		assertEquals("safety_escape", escape.goal().type());
		assertEquals(Priority.EMERGENCY, escape.goal().priority());
	}

	@Test
	void priorityOutranksAffinityAndFactorsAreComparedLexicographically() {
		EntityMemory memory = new EntityMemory();
		GoalCandidate prey = attack(RABBIT_A, "minecraft:rabbit", Priority.NORMAL);
		GoalCandidate lockedNeutral = attack(ZOMBIE, "minecraft:zombie", Priority.LOCKED);

		Decision priorityWins = engine.decide(WOLF, memory, 0.1, 10, List.of(prey, lockedNeutral)).orElseThrow();
		assertEquals(lockedNeutral.targetId(), priorityWins.goal().targetId());

		GoalCandidate cheapNeutral = attack(ZOMBIE, "minecraft:zombie", Priority.NORMAL).withCost(0.1);
		GoalCandidate expensivePrey = attack(RABBIT_A, "minecraft:rabbit", Priority.NORMAL).withCost(5);
		Decision affinityWins = engine.decide(WOLF, memory, 0.1, 10, List.of(cheapNeutral, expensivePrey))
				.orElseThrow();
		assertEquals(expensivePrey.targetId(), affinityWins.goal().targetId());

		GoalCandidate friendly = attack(SHEEP, "minecraft:sheep", Priority.NORMAL);
		Decision notFriendly = engine.decide(WOLF, memory, 0.1, 10, List.of(friendly, cheapNeutral)).orElseThrow();
		assertEquals(cheapNeutral.targetId(), notFriendly.goal().targetId());
	}

	@Test
	void localRelationAndAggroBandBreakTiesBeforeCost() {
		EntityMemory memory = new EntityMemory();
		memory.setRelation(RABBIT_A, 0.1);
		memory.setRelation(RABBIT_B, 0.8);

		GoalCandidate rabbitA = attack(RABBIT_A, "minecraft:rabbit", Priority.NORMAL).withCost(0.1);
		GoalCandidate rabbitB = attack(RABBIT_B, "minecraft:rabbit", Priority.NORMAL).withCost(4);
		Decision localWins = engine.decide(WOLF, memory, 0.1, 10, List.of(rabbitA, rabbitB)).orElseThrow();
		assertEquals(RABBIT_B, localWins.goal().targetId());

		GoalCandidate calm = attack(ZOMBIE, "minecraft:zombie", Priority.NORMAL).withAggro(0.3).withCost(0.1);
		GoalCandidate angry = attack(HUSK, "minecraft:husk", Priority.NORMAL).withAggro(0.9).withCost(3);
		Decision aggroWins = engine.decide(WOLF, memory, 0.1, 10, List.of(calm, angry)).orElseThrow();
		assertEquals(HUSK, aggroWins.goal().targetId());

		GoalCandidate belowThreshold = attack(ZOMBIE, "minecraft:zombie", Priority.NORMAL).withAggro(0.4)
				.withCost(0.1);
		GoalCandidate noAggro = attack(HUSK, "minecraft:husk", Priority.NORMAL).withAggro(0).withCost(2);
		Decision costWins = engine.decide(WOLF, memory, 0.1, 10, List.of(belowThreshold, noAggro)).orElseThrow();
		assertEquals(ZOMBIE, costWins.goal().targetId());
	}

	@Test
	void goalCarriesTypeTargetPriorityAndTick() {
		EntityMemory memory = new EntityMemory();
		GoalCandidate rabbit = attack(RABBIT_A, "minecraft:rabbit", Priority.NORMAL);

		Decision decision = engine.decide(WOLF, memory, 0.1, 42, List.of(rabbit)).orElseThrow();
		Goal goal = decision.goal();

		assertEquals("attack:" + RABBIT_A, goal.id());
		assertEquals("minecraft:rabbit", goal.targetType());
		assertEquals(42, goal.createdTick());
		assertEquals(1.0, goal.value());
	}
}
