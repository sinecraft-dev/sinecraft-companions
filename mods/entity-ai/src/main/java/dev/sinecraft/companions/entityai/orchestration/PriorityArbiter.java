package dev.sinecraft.companions.entityai.orchestration;

/** Decides whether a candidate goal may preempt the plan that is currently running. */
public final class PriorityArbiter {
	/** Returns whether a candidate at the given level may replace a running plan at the current level. */
	public boolean canPreempt(Priority candidate, Priority current) {
		if (candidate == null) {
			throw new IllegalArgumentException("candidate priority is required");
		}
		if (current == null) {
			return true;
		}
		return switch (current) {
			case NORMAL -> candidate == Priority.LOCKED || candidate == Priority.EMERGENCY;
			case LOCKED -> candidate == Priority.EMERGENCY;
			case EMERGENCY -> false;
		};
	}
}
