package dev.sinecraft.companions.entityai;

import dev.sinecraft.companions.entityai.capability.Capability;
import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.capability.ParameterSpec;
import dev.sinecraft.companions.entityai.loop.MinimalAgentLoop;
import dev.sinecraft.companions.entityai.loop.Observation;
import dev.sinecraft.companions.entityai.model.ModelChoice;
import dev.sinecraft.companions.entityai.model.ModelClient;
import dev.sinecraft.companions.entityai.model.ModelException;
import dev.sinecraft.companions.entityai.model.ModelRequest;
import dev.sinecraft.companions.entityai.sandbox.CapabilitySandbox;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinimalAgentLoopTest {
	private final List<Map<String, Object>> executed = new ArrayList<>();

	private CapabilityRegistry moveRegistry() {
		CapabilityRegistry registry = new CapabilityRegistry();
		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of("move_to", "move",
						ParameterSpec.integer("x", "x", -10, 10));
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				executed.add(arguments);
				return CapabilityResult.ok("arrived");
			}
		});
		return registry;
	}

	@Test
	void observesCallsModelValidatesExecutesAndRemembers() {
		CapabilityRegistry registry = moveRegistry();
		CapabilitySandbox sandbox = new CapabilitySandbox(registry, Set.of("move_to"));
		List<ModelRequest> requests = new ArrayList<>();
		ModelClient model = request -> {
			requests.add(request);
			return ModelChoice.of("move_to", Map.of("x", 3));
		};

		MinimalAgentLoop loop = new MinimalAgentLoop(tick -> new Observation(tick, "position 0,0"),
				model, registry, sandbox);

		MinimalAgentLoop.TickResult result = loop.tick();
		assertEquals(MinimalAgentLoop.TickStatus.EXECUTED, result.status());
		assertEquals(List.of(Map.of("x", 3L)), executed);
		assertEquals(1, requests.size());
		assertEquals("position 0,0", requests.get(0).observation());
		assertEquals(1, loop.memory().size());
		assertTrue(loop.memory().recent().get(0).describe().contains("move_to"));

		loop.tick();
		assertEquals(2, requests.size());
		assertTrue(requests.get(1).history().get(0).contains("move_to"));
	}

	@Test
	void sandboxRejectsBadChoiceWithoutExecuting() {
		CapabilityRegistry registry = moveRegistry();
		CapabilitySandbox sandbox = new CapabilitySandbox(registry, Set.of("move_to"));
		ModelClient model = request -> ModelChoice.of("move_to", Map.of("x", 999));

		MinimalAgentLoop loop = new MinimalAgentLoop(tick -> new Observation(tick, "obs"), model, registry, sandbox);

		assertEquals(MinimalAgentLoop.TickStatus.REJECTED, loop.tick().status());
		assertTrue(executed.isEmpty());
		assertEquals(CapabilityResult.Status.REJECTED, loop.memory().recent().get(0).status());
	}

	@Test
	void stopsAfterRepeatedModelFailures() {
		CapabilityRegistry registry = moveRegistry();
		CapabilitySandbox sandbox = new CapabilitySandbox(registry, Set.of("move_to"));
		AtomicInteger calls = new AtomicInteger();
		ModelClient failingModel = request -> {
			calls.incrementAndGet();
			throw new ModelException("offline");
		};

		MinimalAgentLoop loop = new MinimalAgentLoop(tick -> new Observation(tick, "obs"), failingModel,
				registry, sandbox, 1, 2, 8);

		assertEquals(MinimalAgentLoop.TickStatus.MODEL_FAILED, loop.tick().status());
		assertEquals(MinimalAgentLoop.TickStatus.MODEL_FAILED, loop.tick().status());
		assertTrue(loop.isStopped());
		assertEquals(2, calls.get());
		assertEquals(MinimalAgentLoop.TickStatus.STOPPED, loop.tick().status());
	}

	@Test
	void memoryRingDropsOldEntries() {
		CapabilityRegistry registry = moveRegistry();
		CapabilitySandbox sandbox = new CapabilitySandbox(registry, Set.of("move_to"));
		ModelClient model = request -> ModelChoice.of("move_to", Map.of("x", 1));
		MinimalAgentLoop loop = new MinimalAgentLoop(tick -> new Observation(tick, "obs"), model,
				registry, sandbox, 1, 5, 3);

		for (int i = 0; i < 5; i++) {
			loop.tick();
		}
		assertEquals(3, loop.memory().size());
		assertEquals(3L, loop.memory().recent().get(0).tick());
	}

	@Test
	void waitsDecisionInterval() {
		CapabilityRegistry registry = moveRegistry();
		CapabilitySandbox sandbox = new CapabilitySandbox(registry, Set.of("move_to"));
		AtomicInteger calls = new AtomicInteger();
		ModelClient model = request -> {
			calls.incrementAndGet();
			return ModelChoice.of("move_to", Map.of("x", 1));
		};
		MinimalAgentLoop loop = new MinimalAgentLoop(tick -> new Observation(tick, "obs"), model,
				registry, sandbox, 3, 5, 8);

		assertEquals(MinimalAgentLoop.TickStatus.EXECUTED, loop.tick().status());
		assertEquals(MinimalAgentLoop.TickStatus.IDLE, loop.tick().status());
		assertEquals(MinimalAgentLoop.TickStatus.IDLE, loop.tick().status());
		assertEquals(MinimalAgentLoop.TickStatus.EXECUTED, loop.tick().status());
		assertEquals(2, calls.get());
	}
}
