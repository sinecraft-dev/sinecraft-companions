package dev.sinecraft.companions.entityai.orchestration;

import dev.sinecraft.companions.entityai.capability.Capability;
import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.capability.ParameterSpec;
import dev.sinecraft.companions.entityai.sandbox.CapabilitySandbox;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrchestratorTest {
	private final List<String> executed = new ArrayList<>();
	private final List<CapabilityResult> reported = new ArrayList<>();
	private final List<PlanStatus> finished = new ArrayList<>();
	private final List<SafetyInterrupt> interrupts = new ArrayList<>();
	private final AtomicInteger calls = new AtomicInteger();

	private CapabilityRegistry registry() {
		CapabilityRegistry registry = new CapabilityRegistry();
		registry.register(capability("step_ok", CapabilityResult.ok("done")));
		registry.register(capability("step_fail", CapabilityResult.failed("blocked")));
		registry.register(capability("step_stop", CapabilityResult.stop("halt")));
		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of("move", "move", ParameterSpec.integer("x", "x", -10, 10));
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				calls.incrementAndGet();
				executed.add("move");
				return CapabilityResult.ok("moved");
			}
		});
		return registry;
	}

	private Capability capability(String id, CapabilityResult result) {
		return new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of(id, id);
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				calls.incrementAndGet();
				executed.add(id);
				return result;
			}
		};
	}

	private Orchestrator orchestrator(SafetyPolicy policy) {
		CapabilityRegistry registry = registry();
		return new Orchestrator(registry, new CapabilitySandbox(registry, Set.of("move", "step_ok", "step_fail", "step_stop")),
				policy, new OrchestrationListener() {
					@Override
					public void onStepFinished(Plan plan, PlanStep step, CapabilityResult result, long tick) {
						reported.add(result);
					}

					@Override
					public void onInterrupted(Plan plan, SafetyInterrupt interrupt, long tick) {
						interrupts.add(interrupt);
					}

					@Override
					public void onPlanFinished(Plan plan, long tick) {
						finished.add(plan.status());
					}
				});
	}

	@Test
	void runsStepsInOrderAndReportsCompletion() {
		Orchestrator orchestrator = orchestrator((step, last, tick) -> Optional.empty());
		assertTrue(orchestrator.submit("g1", Priority.NORMAL,
				List.of(PlanStep.of("step_ok"), PlanStep.of("step_ok"))));

		orchestrator.tick(1);
		assertEquals(List.of("step_ok"), executed);
		assertEquals(1, orchestrator.activePlan().orElseThrow().nextStepIndex());

		orchestrator.tick(2);
		assertEquals(2, executed.size());
		assertEquals(List.of(PlanStatus.COMPLETED), finished);
		assertTrue(orchestrator.activePlan().isEmpty());
		assertEquals(2, reported.size());
	}

	@Test
	void sandboxRejectsInvalidStepWithoutExecuting() {
		Orchestrator orchestrator = orchestrator((step, last, tick) -> Optional.empty());
		orchestrator.submit("g1", Priority.NORMAL, List.of(new PlanStep("move", Map.of("x", 99))));

		orchestrator.tick(1);

		assertEquals(0, calls.get());
		assertEquals(1, reported.size());
		assertEquals(CapabilityResult.Status.REJECTED, reported.get(0).status());
		assertEquals(List.of(PlanStatus.FAILED), finished);
	}

	@Test
	void unknownCapabilityFailsPlanWithoutExecuting() {
		Orchestrator orchestrator = orchestrator((step, last, tick) -> Optional.empty());
		orchestrator.submit("g1", Priority.NORMAL, List.of(PlanStep.of("not_registered")));

		orchestrator.tick(1);

		assertEquals(CapabilityResult.Status.REJECTED, reported.get(0).status());
		assertEquals(List.of(PlanStatus.FAILED), finished);
	}

	@Test
	void failedOrStoppedStepFailsPlan() {
		Orchestrator failed = orchestrator((step, last, tick) -> Optional.empty());
		failed.submit("g1", Priority.NORMAL, List.of(PlanStep.of("step_fail")));
		failed.tick(1);
		assertEquals(List.of(PlanStatus.FAILED), finished);
		finished.clear();

		Orchestrator stopped = orchestrator((step, last, tick) -> Optional.empty());
		stopped.submit("g2", Priority.NORMAL, List.of(PlanStep.of("step_stop")));
		stopped.tick(1);
		assertEquals(List.of(PlanStatus.FAILED), finished);
	}

	@Test
	void safetyInterruptPausesBeforeStepAndPausedPlanResumesInPlace() {
		Orchestrator orchestrator = orchestrator((step, last, tick) -> tick == 5
				? Optional.of(new SafetyInterrupt(SafetyEvent.DAMAGED, "hit by skeleton"))
				: Optional.empty());
		orchestrator.submit("g1", Priority.NORMAL, List.of(PlanStep.of("step_ok"), PlanStep.of("step_ok")));

		orchestrator.tick(1);
		orchestrator.tick(5);

		assertEquals(1, executed.size());
		assertEquals(1, interrupts.size());
		assertEquals(SafetyEvent.DAMAGED, interrupts.get(0).event());
		assertTrue(orchestrator.activePlan().isEmpty());
		Plan paused = orchestrator.pausedPlan().orElseThrow();
		assertEquals(PlanStatus.PAUSED, paused.status());
		assertEquals(1, paused.nextStepIndex());

		assertTrue(orchestrator.resumePaused());
		assertEquals(PlanStatus.RUNNING, orchestrator.activePlan().orElseThrow().status());
		orchestrator.tick(6);
		assertEquals(2, executed.size());
		assertEquals(List.of(PlanStatus.COMPLETED), finished);
	}

	@Test
	void emergencyPreemptsLockedAndKeepsThePreemptedPlanForResume() {
		Orchestrator orchestrator = orchestrator((step, last, tick) -> Optional.empty());
		orchestrator.submit("locked", Priority.LOCKED,
				List.of(PlanStep.of("step_ok"), PlanStep.of("step_ok")));
		orchestrator.tick(1);

		assertFalse(orchestrator.submit("normal", Priority.NORMAL, List.of(PlanStep.of("step_ok"))));
		assertTrue(orchestrator.submit("emergency", Priority.EMERGENCY, List.of(PlanStep.of("step_ok"))));
		Plan emergency = orchestrator.activePlan().orElseThrow();
		assertEquals("emergency", emergency.goalId());
		assertEquals("locked", orchestrator.pausedPlan().orElseThrow().goalId());
		assertEquals(1, orchestrator.pausedPlan().orElseThrow().nextStepIndex());

		orchestrator.tick(2);
		assertEquals(List.of(PlanStatus.COMPLETED), finished);
		assertTrue(orchestrator.resumePaused());
		orchestrator.tick(3);
		assertEquals(3, executed.size());
		assertEquals(List.of(PlanStatus.COMPLETED, PlanStatus.COMPLETED), finished);
	}
}
