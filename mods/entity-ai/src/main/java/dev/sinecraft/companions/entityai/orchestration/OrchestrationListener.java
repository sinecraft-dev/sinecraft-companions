package dev.sinecraft.companions.entityai.orchestration;

import dev.sinecraft.companions.entityai.capability.CapabilityResult;

/**
 * Receives what orchestration did. Outcomes go through this listener instead of writing memory directly,
 * so the decision and memory system stay in charge of change verdicts and write-back policy.
 */
public interface OrchestrationListener {
	default void onStepFinished(Plan plan, PlanStep step, CapabilityResult result, long tick) {
	}

	default void onInterrupted(Plan plan, SafetyInterrupt interrupt, long tick) {
	}

	default void onPlanFinished(Plan plan, long tick) {
	}
}
