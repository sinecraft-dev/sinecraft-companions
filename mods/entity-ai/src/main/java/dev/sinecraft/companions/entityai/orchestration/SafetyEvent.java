package dev.sinecraft.companions.entityai.orchestration;

/** Event kinds that the safety policy may use to interrupt a running plan. */
public enum SafetyEvent {
	DANGER,
	DAMAGED,
	UNAUTHORIZED,
	INFEASIBLE
}
