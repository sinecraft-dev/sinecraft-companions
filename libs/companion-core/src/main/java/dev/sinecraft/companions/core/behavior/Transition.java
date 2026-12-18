package dev.sinecraft.companions.core.behavior;

/** Outcome of one arbitration tick. */
public enum Transition {
	/** No behavior is active. */
	NONE,
	/** A behavior acquired control where none was active. */
	ACQUIRED,
	/** The active behavior changed (see {@link BehaviorDecision#releaseReason()}). */
	SWITCHED,
	/** The previously active behavior kept control. */
	KEPT,
	/** The active behavior released control and nothing replaced it. */
	RELEASED
}
