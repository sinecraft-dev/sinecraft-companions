package dev.sinecraft.companions.entityai.orchestration;

import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.sandbox.CapabilitySandbox;
import dev.sinecraft.companions.entityai.sandbox.ValidationResult;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Executes plans step by step through the capability sandbox. Every step is validated before it runs, the safety
 * policy may pause the plan before a step, and outcomes are reported to a listener. A paused plan keeps its step
 * position so it can resume without restarting.
 */
public final class Orchestrator {
	private final CapabilityRegistry registry;
	private final CapabilitySandbox sandbox;
	private final SafetyPolicy safety;
	private final OrchestrationListener listener;
	private final PriorityArbiter arbiter = new PriorityArbiter();

	private Plan active;
	private Plan paused;
	private CapabilityResult lastResult;

	public Orchestrator(CapabilityRegistry registry, CapabilitySandbox sandbox, SafetyPolicy safety,
			OrchestrationListener listener) {
		this.registry = Objects.requireNonNull(registry, "registry");
		this.sandbox = Objects.requireNonNull(sandbox, "sandbox");
		this.safety = Objects.requireNonNull(safety, "safety");
		this.listener = listener == null ? new OrchestrationListener() {
		} : listener;
	}

	/**
	 * Submits a plan for a goal. When a plan is running, the new plan starts only if its priority may preempt the
	 * current one; the preempted plan is kept as the paused plan for {@link #resumePaused()}.
	 *
	 * @return whether the plan became the active plan
	 */
	public boolean submit(String goalId, Priority priority, List<PlanStep> steps) {
		if (active != null && !arbiter.canPreempt(priority, active.priority())) {
			return false;
		}
		Plan next = new Plan(goalId, priority, steps);
		if (active != null) {
			active.setStatus(PlanStatus.PAUSED);
			paused = active;
		}
		active = next;
		lastResult = null;
		return true;
	}

	public Optional<Plan> activePlan() {
		return Optional.ofNullable(active);
	}

	public Optional<Plan> pausedPlan() {
		return Optional.ofNullable(paused);
	}

	/** Resumes the paused plan when nothing is running; it continues at the step where it stopped. */
	public boolean resumePaused() {
		if (paused == null || active != null) {
			return false;
		}
		paused.setStatus(PlanStatus.RUNNING);
		active = paused;
		paused = null;
		lastResult = null;
		return true;
	}

	public void cancelActive() {
		if (active != null) {
			active.setStatus(PlanStatus.CANCELLED);
			active = null;
			lastResult = null;
		}
	}

	/** Runs at most one step of the active plan. */
	public void tick(long tick) {
		if (active == null) {
			return;
		}
		PlanStep step = active.steps().get(active.nextStepIndex());
		Optional<SafetyInterrupt> interrupt = safety.check(step, lastResult, tick);
		if (interrupt.isPresent()) {
			active.setStatus(PlanStatus.PAUSED);
			Plan interrupted = active;
			paused = interrupted;
			active = null;
			lastResult = null;
			listener.onInterrupted(interrupted, interrupt.get(), tick);
			return;
		}

		CapabilityResult result = execute(step);
		lastResult = result;
		listener.onStepFinished(active, step, result, tick);
		if (result.status() != CapabilityResult.Status.OK) {
			finish(PlanStatus.FAILED, tick);
			return;
		}
		active.advance();
		if (active.nextStepIndex() >= active.steps().size()) {
			finish(PlanStatus.COMPLETED, tick);
		}
	}

	private CapabilityResult execute(PlanStep step) {
		ValidationResult validation = sandbox.validate(step.capabilityId(), step.arguments());
		if (!validation.accepted()) {
			return new CapabilityResult(CapabilityResult.Status.REJECTED, validation.reason());
		}
		try {
			CapabilityResult result = validation.capability().execute(validation.arguments());
			return result == null ? CapabilityResult.failed("capability returned null") : result;
		} catch (RuntimeException e) {
			return CapabilityResult.failed("capability threw " + e.getClass().getSimpleName() + ": " + e.getMessage());
		}
	}

	private void finish(PlanStatus status, long tick) {
		Plan finished = active;
		finished.setStatus(status);
		active = null;
		lastResult = null;
		listener.onPlanFinished(finished, tick);
	}
}
