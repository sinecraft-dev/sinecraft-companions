package dev.sinecraft.companions.entityai.orchestration;

import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import java.util.Optional;

/** Checks the environment and the previous step result before a plan step is executed. */
@FunctionalInterface
public interface SafetyPolicy {
	/**
	 * Returns an interrupt when the next step must not run.
	 *
	 * @param nextStep the step about to execute
	 * @param lastResult result of the previous step in the same plan, or {@code null} before the first step
	 * @param tick current game tick
	 */
	Optional<SafetyInterrupt> check(PlanStep nextStep, CapabilityResult lastResult, long tick);
}
