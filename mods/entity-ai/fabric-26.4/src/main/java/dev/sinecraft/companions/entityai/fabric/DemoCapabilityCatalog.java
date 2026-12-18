package dev.sinecraft.companions.entityai.fabric;

import dev.sinecraft.companions.entityai.capability.Capability;
import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.capability.ParameterSpec;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Core, movement, group and timing capabilities of the demo catalog. */
public final class DemoCapabilityCatalog {
	public interface Context {
		List<Mob> mobs();

		Mob anchor();

		long gameTick();

		void followNearestPlayer(double radius, int seconds);

		void holdFor(long ticks);
	}

	final CapabilityRegistry registry;
	final Context ctx;
	private final List<String> ids = new ArrayList<>();

	public DemoCapabilityCatalog(CapabilityRegistry registry, Context ctx) {
		this.registry = registry;
		this.ctx = ctx;
	}

	public List<String> ids() {
		return List.copyOf(ids);
	}

	public DemoCapabilityCatalog registerAll() {
		registerCore();
		registerMovement();
		registerGroup();
		registerTiming();
		new DemoCapabilityExtras(this).register();
		return this;
	}

	void add(String id, String description, List<ParameterSpec> parameters,
			Function<Map<String, Object>, CapabilityResult> body) {
		ids.add(id);
		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return new CapabilityDescriptor(id, description, "", parameters);
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				return body.apply(arguments);
			}
		});
	}

	void add(String id, String description, Function<Map<String, Object>, CapabilityResult> body) {
		add(id, description, List.of(), body);
	}

	static double num(Map<String, Object> args, String key) {
		return ((Number) args.get(key)).doubleValue();
	}

	static long longNum(Map<String, Object> args, String key) {
		return ((Number) args.get(key)).longValue();
	}

	static String text(Map<String, Object> args, String key) {
		Object value = args.get(key);
		return value == null ? "" : String.valueOf(value);
	}

	static boolean flag(Map<String, Object> args, String key, boolean fallback) {
		Object value = args.get(key);
		return value instanceof Boolean b ? b : fallback;
	}

	List<Mob> mobs() {
		return ctx.mobs();
	}

	Mob anchor() {
		return ctx.anchor();
	}

	Player nearestPlayer(Mob reference, double range) {
		Level level = reference.level();
		return level.getEntitiesOfClass(Player.class, reference.getBoundingBox().inflate(range),
						player -> player.isAlive() && !player.isSpectator()).stream()
				.min(Comparator.comparingDouble(player -> player.distanceToSqr(reference)))
				.orElse(null);
	}

	CapabilityResult moveAll(double x, double y, double z, double speed) {
		List<Mob> list = mobs();
		int started = 0;
		int tooFar = 0;
		int noPath = 0;
		for (int i = 0; i < list.size(); i++) {
			Mob mob = list.get(i);
			double tx = x;
			double tz = z;
			if (list.size() > 1) {
				tx += ((i % 3) - 1) * 0.9;
				tz += ((i / 3) % 3 - 1) * 0.9;
			}
			if (mob.distanceToSqr(tx, y, tz) > 64.0 * 64.0) {
				tooFar++;
				continue;
			}
			if (mob.getNavigation().moveTo(tx, y, tz, speed)) {
				started++;
			} else {
				noPath++;
			}
		}
		if (started == 0) {
			return CapabilityResult.failed("no mob could move (too far: " + tooFar + ", no path: " + noPath + ")");
		}
		return CapabilityResult.ok("moving " + started + " mob(s) toward (" + (int) x + ", " + (int) y + ", " + (int) z + ")");
	}

	private CapabilityResult moveRelativeAll(double forward, double right, double speed) {
		Mob ref = anchor();
		double yaw = Math.toRadians(ref.getYRot());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		double rx = -Math.cos(yaw);
		double rz = -Math.sin(yaw);
		List<Mob> list = mobs();
		int started = 0;
		for (Mob mob : list) {
			double tx = mob.getX() + fx * forward + rx * right;
			double tz = mob.getZ() + fz * forward + rz * right;
			if (mob.getNavigation().moveTo(tx, mob.getY(), tz, speed)) {
				started++;
			}
		}
		if (started == 0) {
			return CapabilityResult.failed("no path for relative movement");
		}
		return CapabilityResult.ok("relative move forward=" + forward + " right=" + right + " for " + started + " mob(s)");
	}

	CapabilityResult lookAll(double x, double y, double z) {
		for (Mob mob : mobs()) {
			mob.getLookControl().setLookAt(x, y, z);
		}
		return CapabilityResult.ok(String.format("looking at (%.1f, %.1f, %.1f)", x, y, z));
	}

	void stopAllNavigation() {
		for (Mob mob : mobs()) {
			if (mob.isAlive()) {
				mob.getNavigation().stop();
			}
		}
	}

	boolean typeMatches(Mob mob, String wanted) {
		if (wanted == null || wanted.isBlank()) {
			return true;
		}
		String normalized = wanted.toLowerCase();
		if (normalized.startsWith("minecraft:")) {
			normalized = normalized.substring("minecraft:".length());
		}
		String shortName = mob.getType().toShortString().toLowerCase();
		if (shortName.startsWith("minecraft:")) {
			shortName = shortName.substring("minecraft:".length());
		}
		return shortName.equals(normalized) || shortName.endsWith(":" + normalized);
	}

	static String describeEntity(Entity entity) {
		StringBuilder out = new StringBuilder();
		out.append(entity.getType().toShortString());
		if (entity instanceof LivingEntity living) {
			out.append(String.format(" hp=%.1f/%.1f", living.getHealth(), living.getMaxHealth()));
		}
		out.append(String.format(" pos=(%.1f, %.1f, %.1f)", entity.getX(), entity.getY(), entity.getZ()));
		out.append(" uuid=").append(entity.getUUID());
		return out.toString();
	}

	private void registerCore() {
		add("gather_around_player",
				"Gather every controlled mob into a tight ring around the nearest player and keep following the player. Use this for the main gather demo.",
				List.of(ParameterSpec.optionalInteger("seconds", "Seconds to keep gathering (5-120), default 30", 5, 120)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player within 64 blocks");
					}
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 30;
					ctx.followNearestPlayer(2.4, seconds);
					return CapabilityResult.ok("gathering " + mobs().size() + " mob(s) around "
							+ player.getName().getString() + " for " + seconds + "s");
				});
		add("approach_player",
				"Walk toward the nearest player and keep approaching for some seconds. Use this to get close to the player.",
				List.of(ParameterSpec.optionalInteger("seconds", "Seconds to approach (5-120), default 30", 5, 120)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player within 64 blocks");
					}
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 30;
					ctx.followNearestPlayer(2.0, seconds);
					return CapabilityResult.ok("approaching " + player.getName().getString() + " for " + seconds + "s");
				});
		add("move_to", "Walk toward a world coordinate (within 64 blocks).",
				List.of(ParameterSpec.number("x", "Target world X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Target world Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Target world Z", -30_000_000, 30_000_000)),
				args -> moveAll(num(args, "x"), num(args, "y"), num(args, "z"), 1.0));
		add("look_at", "Turn every controlled mob to look at a world coordinate.",
				List.of(ParameterSpec.number("x", "Target world X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Target world Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Target world Z", -30_000_000, 30_000_000)),
				args -> lookAll(num(args, "x"), num(args, "y"), num(args, "z")));
		add("wait", "Pause the decision loop for some ticks.",
				List.of(ParameterSpec.integer("ticks", "Ticks to wait (1-40)", 1, 40)),
				args -> {
					long ticks = longNum(args, "ticks");
					ctx.holdFor(ticks);
					return CapabilityResult.ok("waited " + ticks + " ticks");
				});
		add("stop", "Release control of all mobs in this session.",
				args -> CapabilityResult.stop("released by model"));
	}

	private void registerMovement() {
		add("walk_to", "Walk slowly toward a world coordinate (within 64 blocks).",
				List.of(ParameterSpec.number("x", "Target world X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Target world Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Target world Z", -30_000_000, 30_000_000)),
				args -> moveAll(num(args, "x"), num(args, "y"), num(args, "z"), 0.8));
		add("sprint_to", "Run toward a world coordinate (within 64 blocks) at higher speed.",
				List.of(ParameterSpec.number("x", "Target world X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Target world Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Target world Z", -30_000_000, 30_000_000)),
				args -> {
					for (Mob mob : mobs()) {
						mob.setSprinting(true);
					}
					return moveAll(num(args, "x"), num(args, "y"), num(args, "z"), 1.5);
				});
		add("move_relative", "Move relative to current facing: forward blocks (negative = backward) and right blocks (negative = left).",
				List.of(ParameterSpec.number("forward", "Blocks forward", -30, 30),
						ParameterSpec.number("right", "Blocks to the right", -30, 30)),
				args -> moveRelativeAll(num(args, "forward"), num(args, "right"), 1.0));
		add("move_forward", "Walk forward relative to current facing.",
				List.of(ParameterSpec.number("distance", "Distance in blocks", 0.5, 30)),
				args -> moveRelativeAll(num(args, "distance"), 0, 1.0));
		add("move_backward", "Walk backward relative to current facing.",
				List.of(ParameterSpec.number("distance", "Distance in blocks", 0.5, 30)),
				args -> moveRelativeAll(-num(args, "distance"), 0, 1.0));
		add("strafe_left", "Strafe left relative to current facing.",
				List.of(ParameterSpec.number("distance", "Distance in blocks", 0.5, 30)),
				args -> moveRelativeAll(0, -num(args, "distance"), 1.0));
		add("strafe_right", "Strafe right relative to current facing.",
				List.of(ParameterSpec.number("distance", "Distance in blocks", 0.5, 30)),
				args -> moveRelativeAll(0, num(args, "distance"), 1.0));
		add("jump", "Make every controlled mob jump.", args -> {
			for (Mob mob : mobs()) {
				mob.getJumpControl().jump();
			}
			return CapabilityResult.ok("jumping");
		});
		add("stop_moving", "Stop pathfinding for every controlled mob.", args -> {
			stopAllNavigation();
			return CapabilityResult.ok("stopped moving");
		});
		add("look_at_player", "Turn to look at the nearest player.", args -> {
			Player player = nearestPlayer(anchor(), 64.0);
			if (player == null) {
				return CapabilityResult.failed("no player nearby");
			}
			return lookAll(player.getX(), player.getEyeY(), player.getZ());
		});
		add("look_at_nearest_mob", "Turn to look at the nearest other mob within 16 blocks.", args -> {
			Mob nearest = nearestOtherMob(16.0);
			if (nearest == null) {
				return CapabilityResult.failed("no other mob nearby");
			}
			return lookAll(nearest.getX(), nearest.getEyeY(), nearest.getZ());
		});
		add("turn_yaw", "Rotate every mob by a number of degrees (positive = clockwise/right).",
				List.of(ParameterSpec.number("degrees", "Degrees to turn", -180, 180)),
				args -> {
					double delta = num(args, "degrees");
					for (Mob mob : mobs()) {
						setYaw(mob, mob.getYRot() + delta);
					}
					return CapabilityResult.ok("turned " + delta + " degrees");
				});
		add("set_yaw", "Set absolute yaw (0=south, 90=west, 180=north, -90=east).",
				List.of(ParameterSpec.number("degrees", "Absolute yaw", -360, 360)),
				args -> {
					double yaw = num(args, "degrees");
					for (Mob mob : mobs()) {
						setYaw(mob, yaw);
					}
					return CapabilityResult.ok("yaw set to " + yaw);
				});
		add("set_pitch", "Set absolute pitch (positive = look down, negative = look up).",
				List.of(ParameterSpec.number("degrees", "Absolute pitch", -90, 90)),
				args -> {
					float pitch = (float) Math.max(-90, Math.min(90, num(args, "degrees")));
					for (Mob mob : mobs()) {
						mob.setXRot(pitch);
					}
					return CapabilityResult.ok("pitch set to " + pitch);
				});
		add("face_cardinal", "Face a compass direction: north, south, east or west.",
				List.of(ParameterSpec.text("direction", "north, south, east or west")),
				args -> {
					String dir = text(args, "direction").toLowerCase();
					float yaw = switch (dir) {
						case "south" -> 0f;
						case "west" -> 90f;
						case "north" -> 180f;
						case "east" -> -90f;
						default -> Float.NaN;
					};
					if (Float.isNaN(yaw)) {
						return CapabilityResult.failed("unknown direction: " + dir);
					}
					for (Mob mob : mobs()) {
						setYaw(mob, yaw);
					}
					return CapabilityResult.ok("facing " + dir);
				});
		add("wander", "Walk to a random position within a radius of the current position.",
				List.of(ParameterSpec.number("radius", "Search radius in blocks", 2, 16)),
				args -> {
					double radius = num(args, "radius");
					int moved = 0;
					for (Mob mob : mobs()) {
						double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2;
						double dist = radius * (0.4 + ThreadLocalRandom.current().nextDouble() * 0.6);
						if (mob.getNavigation().moveTo(mob.getX() + Math.cos(angle) * dist, mob.getY(),
								mob.getZ() + Math.sin(angle) * dist, 1.0)) {
							moved++;
						}
					}
					return moved > 0 ? CapabilityResult.ok("wandering " + moved + " mob(s)")
							: CapabilityResult.failed("no path for wander");
				});
		add("wander_near_player", "Walk to a random position near the nearest player.",
				List.of(ParameterSpec.number("radius", "Radius around player", 3, 16)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player nearby");
					}
					double radius = num(args, "radius");
					int moved = 0;
					for (Mob mob : mobs()) {
						double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2;
						double dist = 2.0 + ThreadLocalRandom.current().nextDouble() * Math.max(0.5, radius - 2.0);
						if (mob.getNavigation().moveTo(player.getX() + Math.cos(angle) * dist, player.getY(),
								player.getZ() + Math.sin(angle) * dist, 1.0)) {
							moved++;
						}
					}
					return moved > 0 ? CapabilityResult.ok("wandering " + moved + " mob(s) near player")
							: CapabilityResult.failed("no path");
				});
		add("swim_up", "Push every mob upward (useful in water).", args -> {
			for (Mob mob : mobs()) {
				mob.setDeltaMovement(0, 0.3, 0);
			}
			return CapabilityResult.ok("swimming up");
		});
		add("swim_down", "Push every mob downward (useful in water).", args -> {
			for (Mob mob : mobs()) {
				mob.setDeltaMovement(0, -0.3, 0);
			}
			return CapabilityResult.ok("swimming down");
		});
		add("set_walk_speed", "Set the base walk speed multiplier used by later movement.",
				List.of(ParameterSpec.number("multiplier", "Speed multiplier", 0.2, 3.0)),
				args -> {
					float speed = (float) num(args, "multiplier");
					for (Mob mob : mobs()) {
						mob.setSpeed(speed);
					}
					return CapabilityResult.ok("walk speed multiplier set to " + speed);
				});
	}

	void setYaw(Mob mob, double yaw) {
		float normalized = (float) (((yaw % 360) + 540) % 360 - 180);
		mob.setYRot(normalized);
		mob.setYHeadRot(normalized);
		mob.setYBodyRot(normalized);
	}

	private Mob nearestOtherMob(double range) {
		Mob anchor = anchor();
		Set<UUID> own = mobs().stream().map(Mob::getUUID).collect(Collectors.toSet());
		return anchor.level().getEntitiesOfClass(Mob.class, anchor.getBoundingBox().inflate(range),
						mob -> mob.isAlive() && !own.contains(mob.getUUID())).stream()
				.min(Comparator.comparingDouble(mob -> mob.distanceToSqr(anchor)))
				.orElse(null);
	}

	private void registerGroup() {
		add("follow_player", "Follow the nearest player at a comfortable distance for some seconds.",
				List.of(ParameterSpec.optionalInteger("seconds", "Seconds to follow (5-120), default 30", 5, 120)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player nearby");
					}
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 30;
					ctx.followNearestPlayer(3.0, seconds);
					return CapabilityResult.ok("following " + player.getName().getString() + " for " + seconds + "s");
				});
		add("come_to_player", "Walk right up to the nearest player and stay close for some seconds.",
				List.of(ParameterSpec.optionalInteger("seconds", "Seconds to stay close (5-120), default 20", 5, 120)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player nearby");
					}
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 20;
					ctx.followNearestPlayer(1.4, seconds);
					return CapabilityResult.ok("coming to " + player.getName().getString());
				});
		add("circle_player", "Form a ring around the nearest player at the given radius and keep following for some seconds.",
				List.of(ParameterSpec.number("radius", "Ring radius in blocks", 1.5, 12),
						ParameterSpec.optionalInteger("seconds", "Seconds (5-120), default 30", 5, 120)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player nearby");
					}
					double radius = num(args, "radius");
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 30;
					ctx.followNearestPlayer(radius, seconds);
					return CapabilityResult.ok("circling " + player.getName().getString() + " at radius " + radius);
				});
		add("stay_near_player", "Keep every mob within a loose radius around the nearest player for some seconds.",
				List.of(ParameterSpec.optionalInteger("seconds", "Seconds (5-120), default 30", 5, 120)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player nearby");
					}
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 30;
					ctx.followNearestPlayer(6.0, seconds);
					return CapabilityResult.ok("staying near " + player.getName().getString());
				});
		add("surround_player", "Spread the mobs evenly in a circle around the nearest player for some seconds.",
				List.of(ParameterSpec.number("radius", "Circle radius in blocks", 2, 12),
						ParameterSpec.optionalInteger("seconds", "Seconds (5-120), default 30", 5, 120)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player nearby");
					}
					double radius = num(args, "radius");
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 30;
					ctx.followNearestPlayer(radius, seconds);
					return CapabilityResult.ok("surrounding " + player.getName().getString() + " at radius " + radius);
				});
		add("line_up", "Form a line behind the nearest player.",
				List.of(ParameterSpec.optionalInteger("spacing", "Spacing in blocks (1-4), default 2", 1, 4)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player nearby");
					}
					double spacing = args.get("spacing") instanceof Number n ? n.intValue() : 2;
					Vec3 look = player.getLookAngle();
					double perpX = look.z;
					double perpZ = -look.x;
					double baseX = player.getX() - look.x * 3.0;
					double baseZ = player.getZ() - look.z * 3.0;
					List<Mob> list = mobs();
					int moved = 0;
					for (int i = 0; i < list.size(); i++) {
						double offset = (i - (list.size() - 1) / 2.0) * spacing;
						Mob mob = list.get(i);
						if (mob.getNavigation().moveTo(baseX + perpX * offset, player.getY(), baseZ + perpZ * offset, 1.0)) {
							moved++;
						}
					}
					return moved > 0 ? CapabilityResult.ok("lining up " + moved + " mob(s)")
							: CapabilityResult.failed("no path for line_up");
				});
		add("spread_out", "Spread every mob onto a ring around their current average position.",
				List.of(ParameterSpec.number("radius", "Ring radius in blocks", 2, 12)),
				args -> {
					double radius = num(args, "radius");
					double cx = 0;
					double cy = 0;
					double cz = 0;
					for (Mob mob : mobs()) {
						cx += mob.getX();
						cy += mob.getY();
						cz += mob.getZ();
					}
					int count = mobs().size();
					cx /= count;
					cy /= count;
					cz /= count;
					double phase = ThreadLocalRandom.current().nextDouble() * Math.PI * 2;
					int moved = 0;
					for (int i = 0; i < count; i++) {
						double angle = phase + Math.PI * 2.0 * i / count;
						Mob mob = mobs().get(i);
						if (mob.getNavigation().moveTo(cx + Math.cos(angle) * radius, cy, cz + Math.sin(angle) * radius, 1.0)) {
							moved++;
						}
					}
					return moved > 0 ? CapabilityResult.ok("spreading " + moved + " mob(s)")
							: CapabilityResult.failed("no path for spread_out");
				});
		add("follow_nearest_mob", "Walk to a nearby mob that is not controlled by this session.",
				List.of(ParameterSpec.optionalInteger("radius", "Search radius (4-32), default 16", 4, 32)),
				args -> {
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 16;
					Mob target = nearestOtherMob(radius);
					if (target == null) {
						return CapabilityResult.failed("no other mob nearby");
					}
					return moveAll(target.getX(), target.getY(), target.getZ(), 1.0);
				});
		add("flee_from_player", "Run away from the nearest player.",
				List.of(ParameterSpec.number("distance", "Distance to run (2-30)", 2, 30)),
				args -> {
					Player player = nearestPlayer(anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player nearby");
					}
					double distance = num(args, "distance");
					double dx = anchor().getX() - player.getX();
					double dz = anchor().getZ() - player.getZ();
					double len = Math.hypot(dx, dz);
					if (len < 0.001) {
						dx = 1;
						dz = 0;
						len = 1;
					}
					return moveAll(anchor().getX() + dx / len * distance, anchor().getY(),
							anchor().getZ() + dz / len * distance, 1.4);
				});
	}

	private void registerTiming() {
		add("hold", "Pause model decisions for some seconds while movement continues.",
				List.of(ParameterSpec.optionalInteger("seconds", "Seconds (1-120), default 5", 1, 120)),
				args -> {
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 5;
					ctx.holdFor(seconds * 20L);
					return CapabilityResult.ok("holding decisions for " + seconds + "s");
				});
	}

	CapabilityResult breakBlock(BlockPos pos) {
		Level level = anchor().level();
		BlockState state = level.getBlockState(pos);
		if (state.isAir()) {
			return CapabilityResult.failed("block at " + pos + " is air");
		}
		boolean ok = level.destroyBlock(pos, true, anchor(), 3);
		return ok ? CapabilityResult.ok("broke " + state.getBlock().getName().getString() + " at " + pos)
				: CapabilityResult.failed("could not break block");
	}

	CapabilityResult breakBlocksMatching(TagKey<Block> tag, int radius, int count) {
		Level level = anchor().level();
		BlockPos center = anchor().blockPosition();
		int broken = 0;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
				center.offset(radius, radius, radius))) {
			if (broken >= count) {
				break;
			}
			BlockState state = level.getBlockState(pos);
			if (!state.isAir() && state.is(tag)) {
				if (level.destroyBlock(pos, true, anchor(), 3)) {
					broken++;
				}
			}
		}
		return broken > 0 ? CapabilityResult.ok("broke " + broken + " block(s)")
				: CapabilityResult.failed("no matching blocks within " + radius);
	}

	CapabilityResult setOpen(BlockPos pos, boolean open) {
		Level level = anchor().level();
		BlockState state = level.getBlockState(pos);
		if (!state.hasProperty(BlockStateProperties.OPEN)) {
			return CapabilityResult.failed("block at " + pos + " is not a door/trapdoor");
		}
		boolean current = state.getValue(BlockStateProperties.OPEN);
		if (current == open) {
			return CapabilityResult.ok("already " + (open ? "open" : "closed"));
		}
		level.setBlock(pos, state.setValue(BlockStateProperties.OPEN, open), 3);
		return CapabilityResult.ok((open ? "opened" : "closed") + " at " + pos);
	}

	CapabilityResult toggleOpen(BlockPos pos) {
		Level level = anchor().level();
		BlockState state = level.getBlockState(pos);
		if (!state.hasProperty(BlockStateProperties.OPEN)) {
			return CapabilityResult.failed("block at " + pos + " is not a door/trapdoor");
		}
		boolean next = !state.getValue(BlockStateProperties.OPEN);
		level.setBlock(pos, state.setValue(BlockStateProperties.OPEN, next), 3);
		return CapabilityResult.ok((next ? "opened" : "closed") + " at " + pos);
	}

	CapabilityResult nearestDoor(Map<String, Object> args, Boolean open) {
		int radius = args.get("radius") instanceof Number n ? n.intValue() : 4;
		BlockPos center = anchor().blockPosition();
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
				center.offset(radius, radius, radius))) {
			BlockState state = anchor().level().getBlockState(pos);
			if (!state.hasProperty(BlockStateProperties.OPEN)) {
				continue;
			}
			double dist = center.distSqr(pos);
			if (dist < bestDist) {
				bestDist = dist;
				best = pos.immutable();
			}
		}
		if (best == null) {
			return CapabilityResult.failed("no door within " + radius + " blocks");
		}
		return open == null ? toggleOpen(best) : setOpen(best, open);
	}

	CapabilityResult setPowered(BlockPos pos, boolean powered) {
		Level level = anchor().level();
		BlockState state = level.getBlockState(pos);
		if (!state.hasProperty(BlockStateProperties.POWERED)) {
			return CapabilityResult.failed("block at " + pos + " has no powered property");
		}
		level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, powered), 3);
		return CapabilityResult.ok("powered=" + powered + " at " + pos);
	}

	CapabilityResult togglePowered(BlockPos pos) {
		Level level = anchor().level();
		BlockState state = level.getBlockState(pos);
		if (!state.hasProperty(BlockStateProperties.POWERED)) {
			return CapabilityResult.failed("block at " + pos + " has no powered property");
		}
		boolean next = !state.getValue(BlockStateProperties.POWERED);
		level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, next), 3);
		return CapabilityResult.ok("powered=" + next + " at " + pos);
	}

	static ItemStack itemStack(String id) {
		String value = id.trim();
		if (value.isEmpty()) {
			return null;
		}
		Identifier loc = Identifier.tryParse(value.contains(":") ? value : "minecraft:" + value);
		if (loc == null) {
			return null;
		}
		Item item = BuiltInRegistries.ITEM.getValue(loc);
		if (item == null || item == Items.AIR) {
			return null;
		}
		return new ItemStack(item);
	}

	static EquipmentSlot equipmentSlot(String name) {
		return switch (name.toLowerCase()) {
			case "main_hand" -> EquipmentSlot.MAINHAND;
			case "off_hand" -> EquipmentSlot.OFFHAND;
			case "head" -> EquipmentSlot.HEAD;
			case "chest" -> EquipmentSlot.CHEST;
			case "legs" -> EquipmentSlot.LEGS;
			case "feet" -> EquipmentSlot.FEET;
			default -> null;
		};
	}

	static ServerLevel serverLevel(Mob mob) {
		return mob.level() instanceof ServerLevel level ? level : null;
	}

	@SuppressWarnings("unused")
	private static Map<String, Integer> countByType(Level level, Mob ref, double radius) {
		Map<String, Integer> counts = new HashMap<>();
		for (Mob mob : level.getEntitiesOfClass(Mob.class, ref.getBoundingBox().inflate(radius), Mob::isAlive)) {
			counts.merge(mob.getType().toShortString(), 1, Integer::sum);
		}
		return counts;
	}
}
