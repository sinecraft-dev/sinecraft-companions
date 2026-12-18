package dev.sinecraft.companions.core.behavior;

/** Why a behavior stopped being the active behavior of a companion. */
public enum ReleaseReason {
	/** The behavior stopped requesting control (finished or no longer applicable). */
	COMPLETED,
	/** A different behavior took over. */
	PREEMPTED,
	/** The behavior was unregistered or the companion's session was cancelled. */
	CANCELLED
}
