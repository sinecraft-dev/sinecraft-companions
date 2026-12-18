package dev.sinecraft.companions.core;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Entry point of the shared companion library mod. The core owns companion registration, behavior
 * arbitration, movement/safety rules and the cross-mod API; it deliberately knows nothing about
 * gameplay concepts such as anchors or patrol routes.
 */
public final class CompanionCore {
	public static final String MOD_ID = "companion_core";
	/** Version of the cross-mod API exposed by this library. */
	public static final String API_VERSION = "0.1.0";

	private static final CompanionRuntime RUNTIME = new CompanionRuntime();
	private static final AtomicBoolean BOOTSTRAPPED = new AtomicBoolean();

	private CompanionCore() {
	}

	/** The process-wide runtime shared by all mods in the suite. */
	public static CompanionRuntime runtime() {
		return RUNTIME;
	}

	/**
	 * Marks the core as initialized. Loader entrypoints call this once during mod initialization.
	 *
	 * @return {@code true} on the first call, {@code false} on subsequent calls
	 */
	public static boolean bootstrap() {
		return BOOTSTRAPPED.compareAndSet(false, true);
	}
}
