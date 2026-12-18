package dev.sinecraft.companions.entityai.framework;

import dev.sinecraft.companions.entityai.capability.Capability;
import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.capability.ParameterSpec;
import dev.sinecraft.companions.entityai.decision.Decision;
import dev.sinecraft.companions.entityai.decision.DecisionConfig;
import dev.sinecraft.companions.entityai.decision.DecisionEngine;
import dev.sinecraft.companions.entityai.decision.GoalCandidate;
import dev.sinecraft.companions.entityai.knowledge.KnowledgeBase;
import dev.sinecraft.companions.entityai.knowledge.SpeciesTemplate;
import dev.sinecraft.companions.entityai.memory.ActionOutcome;
import dev.sinecraft.companions.entityai.memory.EntityMemory;
import dev.sinecraft.companions.entityai.memory.MentalState;
import dev.sinecraft.companions.entityai.memory.PhysicalState;
import dev.sinecraft.companions.entityai.orchestration.OrchestrationListener;
import dev.sinecraft.companions.entityai.orchestration.Orchestrator;
import dev.sinecraft.companions.entityai.orchestration.Plan;
import dev.sinecraft.companions.entityai.orchestration.PlanStep;
import dev.sinecraft.companions.entityai.orchestration.Priority;
import dev.sinecraft.companions.entityai.sandbox.CapabilitySandbox;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FrameworkIntegrationTest {
	private static final String WOLF = "minecraft:wolf";
	private static final UUID RABBIT = UUID.fromString("00000000-0000-0000-0000-000000000101");
	private static final UUID ZOMBIE = UUID.fromString("00000000-0000-0000-0000-000000000102");

	private final List<String> executed = new ArrayList<>();

	private CapabilityRegistry registry() {
		CapabilityRegistry registry = new CapabilityRegistry();
		registry.register(capability("move_to", "walk to target", ParameterSpec.integer("x", "x", -10, 10)));
		registry.register(capability("attack", "attack target"));
		registry.register(capability("wait", "wait in place"));
		return registry;
	}

	private Capability capability(String id, String description, ParameterSpec... parameters) {
		return new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of(id, description, parameters);
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				executed.add(id);
				return CapabilityResult.ok("did " + id);
			}
		};
	}

	@Test
	void decisionMemoryKnowledgeAndOrchestrationWorkTogether() {
		KnowledgeBase knowledge = KnowledgeBase.empty().apply(new KnowledgeBase.KnowledgeUpdate(
				SpeciesTemplate.builder(WOLF)
						.prey("minecraft:rabbit")
						.hostile("minecraft:skeleton")
						.capabilities("move_to", "attack", "wait")
						.build(),
				0, "player"));
		DecisionConfig config = new DecisionConfig(0.4, 0.3, 0.5, 0.5, 0.5, "safety_escape");
		DecisionEngine engine = new DecisionEngine(knowledge, config);

		EntityMemory memory = new EntityMemory();
		memory.updatePhysical(PhysicalState.full(20));
		memory.updateMental(new MentalState(0.8, 0.8, 0.1));
		memory.setRelation(ZOMBIE, -0.6);
		memory.setRelation(RABBIT, 0.2);

		CapabilityRegistry registry = registry();
		Orchestrator orchestrator = new Orchestrator(registry,
				new CapabilitySandbox(registry, Set.of("move_to", "attack", "wait")),
				(step, last, tick) -> Optional.empty(), new OrchestrationListener() {
					@Override
					public void onStepFinished(Plan plan, PlanStep step, CapabilityResult result, long tick) {
						memory.recordOutcome(new ActionOutcome(tick, step.capabilityId(), result.status(),
								result.detail()));
					}
				});

		List<GoalCandidate> candidates = List.of(
				GoalCandidate.of("attack", RABBIT, "minecraft:rabbit", Priority.NORMAL),
				GoalCandidate.of("attack", ZOMBIE, "minecraft:zombie", Priority.NORMAL));
		Decision first = engine.decide(WOLF, memory, 0.1, 100, candidates).orElseThrow();
		assertEquals(RABBIT, first.goal().targetId());
		memory.saveGoal(first.goal());
		memory.setActiveGoal(first.goal().id());
		assertEquals(first.goal().id(), memory.activeGoal(100).orElseThrow().id());

		assertTrue(orchestrator.submit(first.goal().id(), first.goal().priority(),
				List.of(new PlanStep("move_to", Map.of("x", 5)), new PlanStep("attack", Map.of()))));
		orchestrator.tick(101);
		orchestrator.tick(102);
		assertEquals(List.of("move_to", "attack"), executed);
		assertEquals(2, memory.recentOutcomes().size());
		assertEquals(CapabilityResult.Status.OK, memory.recentOutcomes().get(1).status());

		assertTrue(orchestrator.submit("hunt", Priority.LOCKED,
				List.of(new PlanStep("move_to", Map.of("x", 3)), PlanStep.of("attack"))));
		orchestrator.tick(103);
		assertEquals(3, executed.size());

		Decision escape = engine.decide(WOLF, memory, 0.9, 104, candidates).orElseThrow();
		assertEquals("safety_escape", escape.goal().type());
		assertEquals(Priority.EMERGENCY, escape.goal().priority());
		memory.saveGoal(escape.goal());
		memory.setActiveGoal(escape.goal().id());

		assertTrue(orchestrator.submit(escape.goal().id(), escape.goal().priority(),
				List.of(PlanStep.of("wait"))));
		assertEquals("hunt", orchestrator.pausedPlan().orElseThrow().goalId());
		orchestrator.tick(105);
		assertEquals(List.of("move_to", "attack", "move_to", "wait"), executed);
		assertTrue(orchestrator.activePlan().isEmpty());

		assertTrue(orchestrator.resumePaused());
		orchestrator.tick(106);
		assertEquals(List.of("move_to", "attack", "move_to", "wait", "attack"), executed);
		assertEquals(5, memory.recentOutcomes().size());
		assertEquals(1, knowledge.version());
		assertEquals(0.8, memory.mental().devotion());
	}
}
