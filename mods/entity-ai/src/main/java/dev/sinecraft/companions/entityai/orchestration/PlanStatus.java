package dev.sinecraft.companions.entityai.orchestration;

/** Lifecycle state of one orchestrated plan. */
public enum PlanStatus {
	RUNNING,
	PAUSED,
	COMPLETED,
	FAILED,
	CANCELLED
}
