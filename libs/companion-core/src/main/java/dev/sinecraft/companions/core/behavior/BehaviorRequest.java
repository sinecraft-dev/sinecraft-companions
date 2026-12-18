package dev.sinecraft.companions.core.behavior;

/**
 * A behavior's request for control of a companion during the current tick.
 *
 * @param priority higher values win; ties are resolved in favour of the currently active behavior
 */
public record BehaviorRequest(int priority) {
	public static BehaviorRequest of(int priority) {
		return new BehaviorRequest(priority);
	}
}
