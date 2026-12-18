package dev.sinecraft.companions.entityai.demo;

import dev.sinecraft.companions.entityai.capability.Capability;
import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.capability.ParameterSpec;
import dev.sinecraft.companions.entityai.loop.MinimalAgentLoop;
import dev.sinecraft.companions.entityai.loop.Observation;
import dev.sinecraft.companions.entityai.model.OpenAiCompatibleModelClient;
import dev.sinecraft.companions.entityai.sandbox.CapabilitySandbox;
import java.net.URI;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Console demo of the minimal loop against a local OpenAI-compatible model server.
 * Run with: java ... SimulatedWorldDemo --model &lt;name&gt; [--url http://127.0.0.1:11434/v1]
 */
public final class SimulatedWorldDemo {
	private static final double STEP = 2.0;
	private static final double REACH_DISTANCE = 1.5;

	private final double goalX;
	private final double goalZ;
	private double x;
	private double z;
	private double yaw;
	private double pitch;
	private long tick;

	private SimulatedWorldDemo(double goalX, double goalZ) {
		this.goalX = goalX;
		this.goalZ = goalZ;
	}

	public static void main(String[] args) {
		String url = System.getenv().getOrDefault("ENTITY_AI_MODEL_URL", "http://127.0.0.1:11434/v1");
		String model = System.getenv().getOrDefault("ENTITY_AI_MODEL_NAME", "");
		int ticks = 30;
		double goalX = 10;
		double goalZ = 6;

		for (int i = 0; i < args.length; i++) {
			switch (args[i]) {
				case "--url" -> url = requireValue(args, ++i, "--url");
				case "--model" -> model = requireValue(args, ++i, "--model");
				case "--ticks" -> ticks = Integer.parseInt(requireValue(args, ++i, "--ticks"));
				case "--goal-x" -> goalX = Double.parseDouble(requireValue(args, ++i, "--goal-x"));
				case "--goal-z" -> goalZ = Double.parseDouble(requireValue(args, ++i, "--goal-z"));
				default -> {
					System.err.println("Unknown argument: " + args[i]);
					usage();
					System.exit(2);
				}
			}
		}
		if (model.isBlank()) {
			System.err.println("Missing --model (or ENTITY_AI_MODEL_NAME). Example: --model qwen2.5:3b");
			usage();
			System.exit(2);
		}

		SimulatedWorldDemo world = new SimulatedWorldDemo(goalX, goalZ);
		CapabilityRegistry registry = new CapabilityRegistry();
		Set<String> allowed = new HashSet<>();
		world.registerCapabilities(registry, allowed);
		CapabilitySandbox sandbox = new CapabilitySandbox(registry, allowed);
		OpenAiCompatibleModelClient client = new OpenAiCompatibleModelClient(URI.create(url), model);

		System.out.println("Model endpoint: " + client.endpoint());
		System.out.println("Model: " + client.model());
		System.out.println("Goal: reach (" + goalX + ", " + goalZ + ") from (0, 0)");
		System.out.println("Allowed tools: " + allowed);
		System.out.println();

		MinimalAgentLoop loop = new MinimalAgentLoop(world::observe, client, registry, sandbox);
		for (int i = 0; i < ticks && !loop.isStopped(); i++) {
			MinimalAgentLoop.TickResult result = loop.tick();
			System.out.printf("tick %d: %-12s %s%n", loop.tickCount(), result.status(), result.detail());
			if (world.distanceToGoal() <= REACH_DISTANCE) {
				System.out.println("Reached the goal.");
				break;
			}
		}
		System.out.println();
		System.out.printf("Final position: (%.1f, %.1f), distance to goal: %.1f, stopped=%s%n",
				world.x, world.z, world.distanceToGoal(), loop.isStopped());
	}

	private static String requireValue(String[] args, int index, String name) {
		if (index >= args.length) {
			System.err.println("Missing value for " + name);
			System.exit(2);
		}
		return args[index];
	}

	private static void usage() {
		System.out.println("""
				Usage: SimulatedWorldDemo --model <model-name> [options]
				  --url <base-url>   OpenAI-compatible endpoint (default http://127.0.0.1:11434/v1)
				  --ticks <n>        Maximum loop ticks (default 30)
				  --goal-x <n> --goal-z <n>  Target position (default 10, 6)
				Environment alternatives: ENTITY_AI_MODEL_URL, ENTITY_AI_MODEL_NAME
				""");
	}

	private void registerCapabilities(CapabilityRegistry registry, Set<String> allowed) {
		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return new CapabilityDescriptor("move_to", "Walk toward the given x/z coordinate by up to "
						+ STEP + " blocks.", "uses movement and time",
						java.util.List.of(ParameterSpec.number("x", "Target X coordinate", -1000, 1000),
								ParameterSpec.number("z", "Target Z coordinate", -1000, 1000)));
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				double tx = ((Number) arguments.get("x")).doubleValue();
				double tz = ((Number) arguments.get("z")).doubleValue();
				double dx = tx - x;
				double dz = tz - z;
				double distance = Math.hypot(dx, dz);
				if (distance > 0.0001) {
					double step = Math.min(STEP, distance);
					x += dx / distance * step;
					z += dz / distance * step;
					yaw = Math.toDegrees(Math.atan2(-dx, dz));
					pitch = 0;
					tick++;
				}
				return CapabilityResult.ok(String.format("moved to (%.1f, %.1f), %.1f blocks from goal",
						x, z, distanceToGoal()));
			}
		});
		allowed.add("move_to");

		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of("look_at", "Turn to look at the given x/z coordinate.",
						ParameterSpec.number("x", "Target X coordinate", -1000, 1000),
						ParameterSpec.number("z", "Target Z coordinate", -1000, 1000));
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				double tx = ((Number) arguments.get("x")).doubleValue();
				double tz = ((Number) arguments.get("z")).doubleValue();
				double dx = tx - x;
				double dz = tz - z;
				yaw = Math.hypot(dx, dz) < 0.0001 ? yaw : Math.toDegrees(Math.atan2(-dx, dz));
				pitch = 0;
				tick++;
				return CapabilityResult.ok(String.format("looking yaw=%.1f", yaw));
			}
		});
		allowed.add("look_at");

		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of("wait", "Do nothing for a number of ticks.",
						ParameterSpec.integer("ticks", "Ticks to wait (1-40)", 1, 40));
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				long waitTicks = ((Number) arguments.get("ticks")).longValue();
				tick += waitTicks;
				return CapabilityResult.ok("waited " + waitTicks + " ticks");
			}
		});
		allowed.add("wait");

		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of("stop", "Stop the agent loop.");
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				return CapabilityResult.stop("stopped by model");
			}
		});
		allowed.add("stop");
	}

	private Observation observe(long loopTick) {
		double distance = distanceToGoal();
		String text = String.format("""
				You control a small entity on a flat field.
				Loop tick: %d
				Position: (%.1f, %.1f)
				Facing yaw: %.1f
				Goal position: (%.1f, %.1f)
				Distance to goal: %.1f blocks
				Reach the goal position. Each move_to call walks up to %.1f blocks toward the target.
				""", loopTick, x, z, yaw, goalX, goalZ, distance, STEP);
		return new Observation(loopTick, text);
	}

	private double distanceToGoal() {
		return Math.hypot(goalX - x, goalZ - z);
	}
}
