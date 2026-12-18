package dev.sinecraft.companions.entityai.loop;

import dev.sinecraft.companions.entityai.capability.Capability;
import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.model.ModelChoice;
import dev.sinecraft.companions.entityai.model.ModelClient;
import dev.sinecraft.companions.entityai.model.ModelException;
import dev.sinecraft.companions.entityai.model.ModelRequest;
import dev.sinecraft.companions.entityai.sandbox.CapabilitySandbox;
import dev.sinecraft.companions.entityai.sandbox.ValidationResult;
import java.util.Objects;

/**
 * Smallest complete observe -> model chooses -> sandbox validates -> execute -> remember loop.
 * One call to {@link #tick()} performs at most one decision.
 */
public final class MinimalAgentLoop {
	private final ObservationSource observations;
	private final ModelClient model;
	private final CapabilityRegistry registry;
	private final CapabilitySandbox sandbox;
	private final AgentMemory memory;
	private final int decisionIntervalTicks;
	private final int maxConsecutiveFailures;

	private long tickCount;
	private long lastDecisionTick = Long.MIN_VALUE;
	private int consecutiveFailures;
	private boolean stopped;

	public MinimalAgentLoop(ObservationSource observations, ModelClient model, CapabilityRegistry registry,
			CapabilitySandbox sandbox) {
		this(observations, model, registry, sandbox, 1, 3, 8);
	}

	public MinimalAgentLoop(ObservationSource observations, ModelClient model, CapabilityRegistry registry,
			CapabilitySandbox sandbox, int decisionIntervalTicks, int maxConsecutiveFailures, int memoryCapacity) {
		this.observations = Objects.requireNonNull(observations, "observations");
		this.model = Objects.requireNonNull(model, "model");
		this.registry = Objects.requireNonNull(registry, "registry");
		this.sandbox = Objects.requireNonNull(sandbox, "sandbox");
		if (decisionIntervalTicks < 1) {
			throw new IllegalArgumentException("decisionIntervalTicks must be >= 1");
		}
		if (maxConsecutiveFailures < 1) {
			throw new IllegalArgumentException("maxConsecutiveFailures must be >= 1");
		}
		this.decisionIntervalTicks = decisionIntervalTicks;
		this.maxConsecutiveFailures = maxConsecutiveFailures;
		this.memory = new AgentMemory(memoryCapacity);
	}

	public enum TickStatus {
		IDLE,
		EXECUTED,
		FAILED,
		REJECTED,
		MODEL_FAILED,
		STOPPED
	}

	public record TickResult(TickStatus status, String detail) {
	}

	public TickResult tick() {
		long tick = ++tickCount;
		if (stopped) {
			return new TickResult(TickStatus.STOPPED, "loop is stopped");
		}
		if (lastDecisionTick != Long.MIN_VALUE && tick - lastDecisionTick < decisionIntervalTicks) {
			return new TickResult(TickStatus.IDLE, "waiting for next decision tick");
		}
		lastDecisionTick = tick;

		Observation observation = observations.observe(tick);
		ModelRequest request = new ModelRequest(observation.text(), registry.descriptors(), memory.describeRecent());
		ModelChoice choice;
		try {
			choice = model.choose(request);
		} catch (ModelException e) {
			memory.record(new MemoryEntry(tick, "(model)", null, CapabilityResult.Status.FAILED, e.getMessage()));
			return fail(TickStatus.MODEL_FAILED, e.getMessage());
		}
		if (choice == null || choice.capabilityId() == null) {
			memory.record(new MemoryEntry(tick, "(model)", null, CapabilityResult.Status.REJECTED,
					"model returned no capability"));
			return fail(TickStatus.MODEL_FAILED, "model returned no capability");
		}

		ValidationResult validation = sandbox.validate(choice.capabilityId(), choice.arguments());
		if (!validation.accepted()) {
			memory.record(new MemoryEntry(tick, choice.capabilityId(), choice.arguments(),
					CapabilityResult.Status.REJECTED, validation.reason()));
			return fail(TickStatus.REJECTED, validation.reason());
		}

		CapabilityResult result;
		try {
			Capability capability = validation.capability();
			result = capability.execute(validation.arguments());
			if (result == null) {
				result = CapabilityResult.failed("capability returned null");
			}
		} catch (RuntimeException e) {
			result = CapabilityResult.failed("capability threw " + e.getClass().getSimpleName() + ": " + e.getMessage());
		}
		memory.record(new MemoryEntry(tick, choice.capabilityId(), validation.arguments(), result.status(),
				result.detail()));

		if (result.status() == CapabilityResult.Status.OK) {
			consecutiveFailures = 0;
			return new TickResult(TickStatus.EXECUTED, result.detail());
		}
		if (result.status() == CapabilityResult.Status.STOP) {
			stopped = true;
			return new TickResult(TickStatus.STOPPED, result.detail());
		}
		return fail(TickStatus.FAILED, result.detail());
	}

	private TickResult fail(TickStatus status, String detail) {
		consecutiveFailures++;
		if (consecutiveFailures >= maxConsecutiveFailures) {
			stopped = true;
			return new TickResult(status, detail + " (stopped after " + consecutiveFailures + " failures)");
		}
		return new TickResult(status, detail);
	}

	public void stop() {
		stopped = true;
	}

	public boolean isStopped() {
		return stopped;
	}

	public long tickCount() {
		return tickCount;
	}

	public AgentMemory memory() {
		return memory;
	}
}
