package dev.sinecraft.companions.entityai.knowledge;

import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnowledgeBaseTest {
	private SpeciesTemplate wolf() {
		return SpeciesTemplate.builder("minecraft:wolf")
				.food("minecraft:bone", "minecraft:beef")
				.prey("minecraft:rabbit", "minecraft:sheep")
				.hostile("minecraft:skeleton")
				.friendly("minecraft:wolf")
				.capabilities("approach_player", "attack_nearest_hostile")
				.threshold("flee_health", 4)
				.sensing(new SensingChannel("sight", 16, true, 0.1))
				.build();
	}

	@Test
	void answersRelationsCapabilitiesFoodAndSensing() {
		KnowledgeBase base = KnowledgeBase.empty()
				.apply(new KnowledgeBase.KnowledgeUpdate(wolf(), 0, "player"));

		assertEquals(Relation.PREY, base.relation("minecraft:wolf", "minecraft:rabbit"));
		assertEquals(Relation.HOSTILE, base.relation("minecraft:wolf", "minecraft:skeleton"));
		assertEquals(Relation.FRIENDLY, base.relation("minecraft:wolf", "minecraft:wolf"));
		assertEquals(Relation.NEUTRAL, base.relation("minecraft:wolf", "minecraft:zombie"));
		assertEquals(Relation.NEUTRAL, base.relation("minecraft:unknown", "minecraft:rabbit"));

		assertEquals(Set.of("approach_player", "attack_nearest_hostile"), base.capabilities("minecraft:wolf"));
		assertEquals(Set.of(), base.capabilities("minecraft:unknown"));
		assertTrue(base.isFood("minecraft:wolf", "minecraft:bone"));
		assertFalse(base.isFood("minecraft:wolf", "minecraft:diamond"));
		assertEquals(4.0, base.threshold("minecraft:wolf", "flee_health", 10));
		assertEquals(10.0, base.threshold("minecraft:wolf", "missing", 10));

		SensingChannel sight = base.sensingChannel("minecraft:wolf", "sight").orElseThrow();
		assertEquals(16, sight.range());
		assertTrue(sight.requiresLineOfSight());
		assertTrue(base.sensingChannel("minecraft:wolf", "smell").isEmpty());
	}

	@Test
	void updateRequiresConfirmationOfTheCurrentVersionAndProducesANewVersion() {
		KnowledgeBase base = KnowledgeBase.empty();
		SpeciesTemplate template = wolf();

		assertThrows(IllegalArgumentException.class,
				() -> base.apply(new KnowledgeBase.KnowledgeUpdate(template, 3, "player")));
		assertThrows(IllegalArgumentException.class,
				() -> base.apply(new KnowledgeBase.KnowledgeUpdate(template, 0, " ")));

		KnowledgeBase updated = base.apply(new KnowledgeBase.KnowledgeUpdate(template, 0, "player"));
		assertEquals(1, updated.version());
		assertTrue(updated.find("minecraft:wolf").isPresent());
		assertEquals(0, base.version());
		assertTrue(base.find("minecraft:wolf").isEmpty());
	}
}
