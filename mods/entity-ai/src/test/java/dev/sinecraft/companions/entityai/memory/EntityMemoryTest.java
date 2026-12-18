package dev.sinecraft.companions.entityai.memory;

import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.orchestration.Priority;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityMemoryTest {
	private static final UUID RABBIT = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID ZOMBIE = UUID.fromString("00000000-0000-0000-0000-000000000002");
	private static final UUID SKELETON = UUID.fromString("00000000-0000-0000-0000-000000000003");

	@Test
	void perceptsDeduplicateByIdAndExpireAfterTtl() {
		EntityMemory memory = new EntityMemory();
		memory.perceive(new Percept("p1", 10, RABBIT, "minecraft:rabbit", 1, 2, 3, 5));
		memory.perceive(new Percept("p1", 11, RABBIT, "minecraft:rabbit", 4, 5, 6, 5));

		assertEquals(1, memory.percepts(11).size());
		assertEquals(4, memory.percepts(11).get(0).x());
		assertEquals(1, memory.percepts(15).size());
		assertTrue(memory.percepts(16).isEmpty());

		memory.expire(16);
		assertTrue(memory.percept("p1").isEmpty());
	}

	@Test
	void relationsArePerTargetAndEvictTheLeastRecentlyUsedPair() {
		EntityMemory memory = new EntityMemory(8, 2, 4);
		memory.setRelation(RABBIT, 0.5);
		memory.setRelation(ZOMBIE, -0.5);
		memory.setRelation(SKELETON, 0.2);
		assertEquals(2, memory.relationCount());
		assertTrue(memory.relation(RABBIT).isEmpty());
		assertEquals(-0.5, memory.relation(ZOMBIE).orElseThrow());

		memory.setRelation(SKELETON, 0.9);
		memory.setRelation(RABBIT, 0.1);
		assertEquals(2, memory.relationCount());
		assertTrue(memory.relation(ZOMBIE).isEmpty());
		assertEquals(0.9, memory.relation(SKELETON).orElseThrow());
		assertEquals(0.1, memory.relation(RABBIT).orElseThrow());

		memory.forgetRelation(RABBIT);
		assertTrue(memory.relation(RABBIT).isEmpty());
	}

	@Test
	void goalsExpireAndActiveGoalClearsWithItsGoal() {
		EntityMemory memory = new EntityMemory();
		Goal hunt = new Goal("hunt:rabbit", "hunt", RABBIT, "minecraft:rabbit", 1.0, Priority.NORMAL, 1, 100);
		memory.saveGoal(hunt);
		memory.setActiveGoal("hunt:rabbit");

		assertEquals("hunt:rabbit", memory.activeGoal(50).orElseThrow().id());
		assertEquals(1, memory.activeGoals(50).size());
		assertTrue(memory.activeGoal(100).isEmpty());
		assertTrue(memory.activeGoals(100).isEmpty());

		memory.removeGoal("hunt:rabbit");
		assertTrue(memory.goal("hunt:rabbit").isEmpty());
		assertTrue(memory.activeGoal(50).isEmpty());
		assertThrows(IllegalArgumentException.class, () -> memory.setActiveGoal("missing"));
	}

	@Test
	void physicalMentalAndOutcomeRingAreStored() {
		EntityMemory memory = new EntityMemory(8, 8, 2);
		memory.updatePhysical(new PhysicalState(5, 20, 2, 10, 40, "walking"));
		memory.updateMental(new MentalState(0.7, 0.8, 0.2));

		assertEquals(0.25, memory.physical().healthFraction());
		assertEquals("walking", memory.physical().posture());
		assertEquals(0.7, memory.mental().devotion());

		memory.recordOutcome(new ActionOutcome(1, "move_to", CapabilityResult.Status.OK, "arrived"));
		memory.recordOutcome(new ActionOutcome(2, "attack", CapabilityResult.Status.OK, "hit"));
		memory.recordOutcome(new ActionOutcome(3, "attack", CapabilityResult.Status.FAILED, "missed"));
		assertEquals(2, memory.recentOutcomes().size());
		assertEquals("missed", memory.recentOutcomes().get(1).detail());
		assertFalse(memory.recentOutcomes().isEmpty());
	}
}
