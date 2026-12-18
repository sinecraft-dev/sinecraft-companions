package dev.sinecraft.companions.core;

import dev.sinecraft.companions.core.behavior.BehaviorArbiter;
import dev.sinecraft.companions.core.behavior.BehaviorContext;
import dev.sinecraft.companions.core.behavior.BehaviorDecision;
import dev.sinecraft.companions.core.behavior.BehaviorRegistry;
import dev.sinecraft.companions.core.behavior.CompanionEngine;

/**
 * Aggregate of all shared companion services. Gameplay mods use the singleton in
 * {@link CompanionCore#runtime()} for registration, behavior ticking and soft service lookup;
 * tests and isolated worlds can instantiate their own runtime.
 */
public final class CompanionRuntime {
	private final CompanionRegistry companionTypes = new CompanionRegistry();
	private final BehaviorRegistry behaviors = new BehaviorRegistry();
	private final CompanionServices services = new CompanionServices();
	private final CompanionEvents events = new CompanionEvents();
	private final BehaviorArbiter arbiter = new BehaviorArbiter();
	private final CompanionEngine engine = new CompanionEngine(behaviors, arbiter, events);

	public CompanionRegistry companionTypes() {
		return companionTypes;
	}

	public BehaviorRegistry behaviors() {
		return behaviors;
	}

	public CompanionServices services() {
		return services;
	}

	public CompanionEvents events() {
		return events;
	}

	public BehaviorArbiter arbiter() {
		return arbiter;
	}

	public CompanionEngine engine() {
		return engine;
	}

	public BehaviorDecision tick(BehaviorContext context) {
		return engine.tick(context);
	}
}
