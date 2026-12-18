package dev.sinecraft.companions.entityai.fabric;

import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.capability.ParameterSpec;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Self-state, inspection, combat and world-interaction demo capabilities. */
final class DemoCapabilityExtras {
	private final DemoCapabilityCatalog c;

	DemoCapabilityExtras(DemoCapabilityCatalog catalog) {
		this.c = catalog;
	}

	void register() {
		registerSelf();
		registerInspection();
		registerCombat();
		registerWorld();
	}

	private void registerSelf() {
		c.add("heal_self", "Restore health to every controlled mob.",
				List.of(ParameterSpec.number("amount", "Health to restore", 0.5, 100)),
				args -> {
					float amount = (float) DemoCapabilityCatalog.num(args, "amount");
					for (Mob mob : c.mobs()) {
						mob.setHealth(Math.min(mob.getMaxHealth(), mob.getHealth() + amount));
					}
					return CapabilityResult.ok("healed " + amount);
				});
		c.add("set_health", "Set health of every controlled mob.",
				List.of(ParameterSpec.number("amount", "Health value", 1, 1000)),
				args -> {
					float amount = (float) DemoCapabilityCatalog.num(args, "amount");
					for (Mob mob : c.mobs()) {
						mob.setHealth(Math.max(1f, Math.min(mob.getMaxHealth(), amount)));
					}
					return CapabilityResult.ok("health set to " + amount);
				});
		c.add("extinguish", "Put out fire on every controlled mob.", args -> {
			for (Mob mob : c.mobs()) {
				mob.setRemainingFireTicks(0);
			}
			return CapabilityResult.ok("extinguished");
		});
		c.add("set_on_fire", "Set every controlled mob on fire for some seconds.",
				List.of(ParameterSpec.number("seconds", "Seconds to burn", 1, 30)),
				args -> {
					int ticks = (int) (DemoCapabilityCatalog.num(args, "seconds") * 20);
					for (Mob mob : c.mobs()) {
						mob.setRemainingFireTicks(ticks);
					}
					return CapabilityResult.ok("set on fire for " + ticks + " ticks");
				});
		c.add("set_invisible", "Make every controlled mob invisible or visible.",
				List.of(ParameterSpec.bool("enabled", "true to hide, false to show")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setInvisible(enabled);
					}
					return CapabilityResult.ok("invisible=" + enabled);
				});
		c.add("set_silent", "Make every controlled mob silent or noisy.",
				List.of(ParameterSpec.bool("enabled", "true to silence")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setSilent(enabled);
					}
					return CapabilityResult.ok("silent=" + enabled);
				});
		c.add("set_glowing", "Make every controlled mob glow (visible through blocks).",
				List.of(ParameterSpec.bool("enabled", "true to glow")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setGlowingTag(enabled);
					}
					return CapabilityResult.ok("glowing=" + enabled);
				});
		c.add("set_no_gravity", "Disable or enable gravity for every controlled mob.",
				List.of(ParameterSpec.bool("enabled", "true to disable gravity")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setNoGravity(enabled);
					}
					return CapabilityResult.ok("no_gravity=" + enabled);
				});
		c.add("set_no_ai", "Freeze vanilla AI on every controlled mob.",
				List.of(ParameterSpec.bool("enabled", "true to disable AI")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setNoAi(enabled);
					}
					return CapabilityResult.ok("no_ai=" + enabled);
				});
		c.add("restore_ai", "Re-enable vanilla AI on every controlled mob.", args -> {
			for (Mob mob : c.mobs()) {
				mob.setNoAi(false);
			}
			return CapabilityResult.ok("AI restored");
		});
		c.add("set_persistent", "Mark every controlled mob as persistence required (will not despawn).", args -> {
			for (Mob mob : c.mobs()) {
				mob.setPersistenceRequired();
			}
			return CapabilityResult.ok("marked persistent");
		});
		c.add("set_baby", "Make ageable mobs babies.",
				List.of(ParameterSpec.bool("enabled", "true for baby")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					int changed = 0;
					for (Mob mob : c.mobs()) {
						if (mob instanceof AgeableMob ageable) {
							ageable.setBaby(enabled);
							changed++;
						}
					}
					return changed > 0 ? CapabilityResult.ok("changed " + changed + " mob(s) baby=" + enabled)
							: CapabilityResult.failed("no ageable mob");
				});
		c.add("set_adult", "Make ageable mobs adults.", args -> {
			int changed = 0;
			for (Mob mob : c.mobs()) {
				if (mob instanceof AgeableMob ageable) {
					ageable.setBaby(false);
					changed++;
				}
			}
			return changed > 0 ? CapabilityResult.ok("changed " + changed + " mob(s) to adult")
					: CapabilityResult.failed("no ageable mob");
		});
		c.add("set_custom_name", "Give every controlled mob a custom name.",
				List.of(ParameterSpec.text("name", "Display name")),
				args -> {
					String name = DemoCapabilityCatalog.text(args, "name");
					for (Mob mob : c.mobs()) {
						mob.setCustomName(Component.literal(name));
					}
					return CapabilityResult.ok("named " + name);
				});
		c.add("clear_custom_name", "Remove the custom name from every controlled mob.", args -> {
			for (Mob mob : c.mobs()) {
				mob.setCustomName(null);
			}
			return CapabilityResult.ok("cleared name");
		});
		c.add("set_name_visible", "Show or hide the custom name tag.",
				List.of(ParameterSpec.bool("enabled", "true to show name tag")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setCustomNameVisible(enabled);
					}
					return CapabilityResult.ok("name visible=" + enabled);
				});
		addEquipment("equip_main_hand", EquipmentSlot.MAINHAND, "main hand");
		addEquipment("equip_off_hand", EquipmentSlot.OFFHAND, "off hand");
		addEquipment("equip_head", EquipmentSlot.HEAD, "head");
		addEquipment("equip_chest", EquipmentSlot.CHEST, "chest");
		addEquipment("equip_legs", EquipmentSlot.LEGS, "legs");
		addEquipment("equip_feet", EquipmentSlot.FEET, "feet");
		c.add("clear_equipment", "Clear an equipment slot on every controlled mob.",
				List.of(ParameterSpec.text("slot", "main_hand, off_hand, head, chest, legs or feet")),
				args -> {
					EquipmentSlot slot = DemoCapabilityCatalog.equipmentSlot(DemoCapabilityCatalog.text(args, "slot"));
					if (slot == null) {
						return CapabilityResult.failed("unknown slot");
					}
					for (Mob mob : c.mobs()) {
						mob.setItemSlot(slot, ItemStack.EMPTY);
					}
					return CapabilityResult.ok("cleared " + slot.getName());
				});
		c.add("tame_all", "Tame tamable mobs and set the nearest player as owner.", args -> {
			Player owner = c.nearestPlayer(c.anchor(), 64.0);
			if (owner == null) {
				return CapabilityResult.failed("no player nearby to act as owner");
			}
			int tamed = 0;
			for (Mob mob : c.mobs()) {
				if (mob instanceof TamableAnimal tamable) {
					tamable.setTame(true, true);
					tamable.setOwner(owner);
					tamed++;
				}
			}
			return tamed > 0 ? CapabilityResult.ok("tamed " + tamed + " mob(s)") : CapabilityResult.failed("no tamable mob");
		});
		c.add("untame_all", "Untame tamable mobs and clear their owner.", args -> {
			int changed = 0;
			for (Mob mob : c.mobs()) {
				if (mob instanceof TamableAnimal tamable) {
					tamable.setTame(false, true);
					tamable.setOwner(null);
					changed++;
				}
			}
			return changed > 0 ? CapabilityResult.ok("untamed " + changed + " mob(s)") : CapabilityResult.failed("no tamable mob");
		});
		c.add("sit_all", "Make tamable mobs sit.", args -> {
			int changed = 0;
			for (Mob mob : c.mobs()) {
				if (mob instanceof TamableAnimal tamable) {
					tamable.setOrderedToSit(true);
					changed++;
				}
			}
			return changed > 0 ? CapabilityResult.ok("sit: " + changed) : CapabilityResult.failed("no tamable mob");
		});
		c.add("stand_all", "Make tamable mobs stand up.", args -> {
			int changed = 0;
			for (Mob mob : c.mobs()) {
				if (mob instanceof TamableAnimal tamable) {
					tamable.setOrderedToSit(false);
					changed++;
				}
			}
			return changed > 0 ? CapabilityResult.ok("stand: " + changed) : CapabilityResult.failed("no tamable mob");
		});
		c.add("set_sprinting", "Toggle sprinting flag on every controlled mob.",
				List.of(ParameterSpec.bool("enabled", "true to sprint")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setSprinting(enabled);
					}
					return CapabilityResult.ok("sprinting=" + enabled);
				});
		c.add("set_swimming", "Toggle swimming pose on every controlled mob.",
				List.of(ParameterSpec.bool("enabled", "true to swim")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setSwimming(enabled);
					}
					return CapabilityResult.ok("swimming=" + enabled);
				});
		c.add("set_left_handed", "Make every controlled mob left-handed or right-handed.",
				List.of(ParameterSpec.bool("enabled", "true for left-handed")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setLeftHanded(enabled);
					}
					return CapabilityResult.ok("left_handed=" + enabled);
				});
		c.add("set_air_supply", "Set remaining breath ticks for every controlled mob.",
				List.of(ParameterSpec.integer("ticks", "Air supply ticks", 0, 600)),
				args -> {
					int ticks = (int) DemoCapabilityCatalog.longNum(args, "ticks");
					for (Mob mob : c.mobs()) {
						mob.setAirSupply(ticks);
					}
					return CapabilityResult.ok("air supply set to " + ticks);
				});
		c.add("set_hurt_cooldown", "Make every controlled mob temporarily invulnerable for some ticks.",
				List.of(ParameterSpec.integer("ticks", "Invulnerability ticks", 1, 600)),
				args -> {
					int ticks = (int) DemoCapabilityCatalog.longNum(args, "ticks");
					for (Mob mob : c.mobs()) {
						mob.setInvulnerableTime(ticks);
					}
					return CapabilityResult.ok("hurt cooldown set to " + ticks);
				});
	}

	private void addEquipment(String id, EquipmentSlot slot, String label) {
		c.add(id, "Give every controlled mob an item in its " + label + ".",
				List.of(ParameterSpec.text("item", "Item id, e.g. minecraft:diamond_sword")),
				args -> {
					ItemStack stack = DemoCapabilityCatalog.itemStack(DemoCapabilityCatalog.text(args, "item"));
					if (stack == null) {
						return CapabilityResult.failed("unknown item: " + DemoCapabilityCatalog.text(args, "item"));
					}
					for (Mob mob : c.mobs()) {
						mob.setItemSlot(slot, stack.copy());
					}
					return CapabilityResult.ok("equipped " + stack.getItemName().getString() + " in " + label);
				});
	}

	private void registerInspection() {
		c.add("scan_surroundings", "Report counts of living entities by type around the first mob.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (4-32), default 12", 4, 32)),
				args -> {
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 12;
					List<Mob> list = c.anchor().level().getEntitiesOfClass(Mob.class,
							c.anchor().getBoundingBox().inflate(radius), Mob::isAlive);
					Map<String, Integer> counts = new HashMap<>();
					for (Mob mob : list) {
						counts.merge(mob.getType().toShortString(), 1, Integer::sum);
					}
					return CapabilityResult.ok("entities within " + radius + " blocks: " + counts);
				});
		c.add("list_nearby_mobs", "List nearby mobs with type, distance, health and uuid.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (4-32), default 12", 4, 32),
						ParameterSpec.optionalInteger("limit", "Max entries (1-20), default 8", 1, 20)),
				args -> {
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 12;
					int limit = args.get("limit") instanceof Number n ? n.intValue() : 8;
					List<Mob> list = c.anchor().level().getEntitiesOfClass(Mob.class,
									c.anchor().getBoundingBox().inflate(radius), mob -> mob.isAlive() && mob != c.anchor()).stream()
							.sorted(Comparator.comparingDouble(mob -> mob.distanceToSqr(c.anchor())))
							.limit(limit)
							.collect(Collectors.toList());
					if (list.isEmpty()) {
						return CapabilityResult.ok("no mobs within " + radius + " blocks");
					}
					StringBuilder out = new StringBuilder();
					for (Mob mob : list) {
						out.append(String.format("%s dist=%.1f%n", DemoCapabilityCatalog.describeEntity(mob),
								Math.sqrt(mob.distanceToSqr(c.anchor()))));
					}
					return CapabilityResult.ok(out.toString());
				});
		c.add("list_nearby_players", "List players near the first mob.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (4-64), default 32", 4, 64)),
				args -> {
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 32;
					List<Player> players = c.anchor().level().getEntitiesOfClass(Player.class,
							c.anchor().getBoundingBox().inflate(radius),
							player -> player.isAlive() && !player.isSpectator());
					if (players.isEmpty()) {
						return CapabilityResult.ok("no players within " + radius + " blocks");
					}
					StringBuilder out = new StringBuilder();
					for (Player player : players) {
						out.append(String.format("%s dist=%.1f%n", DemoCapabilityCatalog.describeEntity(player),
								Math.sqrt(player.distanceToSqr(c.anchor()))));
					}
					return CapabilityResult.ok(out.toString());
				});
		c.add("count_mobs", "Count mobs of a given type around the first mob (empty type matches all).",
				List.of(ParameterSpec.optionalText("type", "Mob type, e.g. zombie"),
						ParameterSpec.optionalInteger("radius", "Radius (4-32), default 16", 4, 32)),
				args -> {
					String type = DemoCapabilityCatalog.text(args, "type");
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 16;
					long count = c.anchor().level().getEntitiesOfClass(Mob.class,
							c.anchor().getBoundingBox().inflate(radius),
							mob -> mob.isAlive() && c.typeMatches(mob, type)).size();
					return CapabilityResult.ok(count + " mob(s) matching '" + type + "' within " + radius);
				});
		c.add("find_nearest_mob", "Find the nearest mob of a type around the first mob (empty type matches any).",
				List.of(ParameterSpec.optionalText("type", "Mob type, e.g. sheep"),
						ParameterSpec.optionalInteger("radius", "Radius (4-64), default 16", 4, 64)),
				args -> {
					String type = DemoCapabilityCatalog.text(args, "type");
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 16;
					Mob found = c.anchor().level().getEntitiesOfClass(Mob.class,
									c.anchor().getBoundingBox().inflate(radius),
									mob -> mob.isAlive() && mob != c.anchor() && c.typeMatches(mob, type)).stream()
							.min(Comparator.comparingDouble(mob -> mob.distanceToSqr(c.anchor())))
							.orElse(null);
					return found == null ? CapabilityResult.failed("no matching mob within " + radius)
							: CapabilityResult.ok(DemoCapabilityCatalog.describeEntity(found));
				});
		c.add("find_nearest_player", "Find the nearest player to the first mob.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (4-64), default 32", 4, 64)),
				args -> {
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 32;
					Player player = c.nearestPlayer(c.anchor(), radius);
					return player == null ? CapabilityResult.failed("no player within " + radius)
							: CapabilityResult.ok(DemoCapabilityCatalog.describeEntity(player));
				});
		c.add("get_self_status",
				"Report type, position, health, facing and navigation state of every controlled mob.", args -> {
					StringBuilder out = new StringBuilder();
					for (Mob mob : c.mobs()) {
						out.append(DemoCapabilityCatalog.describeEntity(mob))
								.append(String.format(" yaw=%.1f pitch=%.1f navDone=%s%n", mob.getYRot(),
										mob.getXRot(), mob.getNavigation().isDone()));
					}
					return CapabilityResult.ok(out.toString());
				});
		c.add("get_health", "Report current and max health of every controlled mob.", args -> {
			StringBuilder out = new StringBuilder();
			for (Mob mob : c.mobs()) {
				out.append(String.format("%s: %.1f/%.1f%n", mob.getType().toShortString(), mob.getHealth(),
						mob.getMaxHealth()));
			}
			return CapabilityResult.ok(out.toString());
		});
		c.add("get_position", "Report the position of every controlled mob.", args -> {
			StringBuilder out = new StringBuilder();
			for (Mob mob : c.mobs()) {
				out.append(String.format("%s (%.1f, %.1f, %.1f)%n", mob.getType().toShortString(), mob.getX(),
						mob.getY(), mob.getZ()));
			}
			return CapabilityResult.ok(out.toString());
		});
		c.add("get_player_position", "Report the nearest player's position and distance.", args -> {
			Player player = c.nearestPlayer(c.anchor(), 64.0);
			if (player == null) {
				return CapabilityResult.failed("no player within 64 blocks");
			}
			return CapabilityResult.ok(String.format("%s at (%.1f, %.1f, %.1f), %.1f blocks from first mob",
					player.getName().getString(), player.getX(), player.getY(), player.getZ(),
					Math.sqrt(player.distanceToSqr(c.anchor()))));
		});
		c.add("get_distance_to_player", "Report distance from the first mob to the nearest player.", args -> {
			Player player = c.nearestPlayer(c.anchor(), 128.0);
			if (player == null) {
				return CapabilityResult.failed("no player within 128 blocks");
			}
			return CapabilityResult.ok(String.format("%.2f blocks", Math.sqrt(player.distanceToSqr(c.anchor()))));
		});
		c.add("get_time_of_day", "Report the world time of day.", args -> {
			Level level = c.anchor().level();
			long time = level.getOverworldClockTime() % 24000L;
			String phase = time < 12000 ? "day" : "night";
			return CapabilityResult.ok("clock=" + time + " (" + phase + "), darkOutside=" + level.isDarkOutside());
		});
		c.add("get_weather", "Report whether it is raining.", args ->
				CapabilityResult.ok("raining=" + c.anchor().level().isRaining()));
		c.add("get_dimension", "Report the current dimension.", args ->
				CapabilityResult.ok(c.anchor().level().dimension().identifier().toString()));
		c.add("get_block_at", "Report the block at a world coordinate.",
				List.of(ParameterSpec.number("x", "X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Z", -30_000_000, 30_000_000)),
				args -> {
					BlockPos pos = BlockPos.containing(DemoCapabilityCatalog.num(args, "x"),
							DemoCapabilityCatalog.num(args, "y"), DemoCapabilityCatalog.num(args, "z"));
					BlockState state = c.anchor().level().getBlockState(pos);
					return CapabilityResult.ok(state.getBlock().getName().getString() + " [" + state + "]");
				});
		c.add("get_block_below", "Report the block directly below the first mob.", args -> {
			BlockPos pos = c.anchor().blockPosition().below();
			BlockState state = c.anchor().level().getBlockState(pos);
			return CapabilityResult.ok(state.getBlock().getName().getString() + " [" + state + "]");
		});
		c.add("is_block_solid", "Check whether a world coordinate has a solid collision shape.",
				List.of(ParameterSpec.number("x", "X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Z", -30_000_000, 30_000_000)),
				args -> {
					BlockPos pos = BlockPos.containing(DemoCapabilityCatalog.num(args, "x"),
							DemoCapabilityCatalog.num(args, "y"), DemoCapabilityCatalog.num(args, "z"));
					BlockState state = c.anchor().level().getBlockState(pos);
					boolean solid = !state.getCollisionShape(c.anchor().level(), pos,
							net.minecraft.world.phys.shapes.CollisionContext.empty()).isEmpty();
					return CapabilityResult.ok("solid=" + solid);
				});
		c.add("is_in_water", "Report whether controlled mobs are in water.", args -> {
			List<Mob> list = c.mobs();
			return CapabilityResult.ok(list.stream().filter(Entity::isInWater).count() + "/" + list.size() + " in water");
		});
		c.add("is_on_ground", "Report whether controlled mobs are on ground.", args -> {
			List<Mob> list = c.mobs();
			return CapabilityResult.ok(list.stream().filter(Entity::onGround).count() + "/" + list.size() + " on ground");
		});
		c.add("is_in_lava", "Report whether controlled mobs are in lava.", args -> {
			List<Mob> list = c.mobs();
			return CapabilityResult.ok(list.stream().filter(Entity::isInLava).count() + "/" + list.size() + " in lava");
		});
		c.add("get_light_level", "Report sky darkness and light at the first mob.", args -> {
			Level level = c.anchor().level();
			BlockPos pos = c.anchor().blockPosition();
			return CapabilityResult.ok("skyDarken=" + level.getSkyDarken() + " darkOutside=" + level.isDarkOutside()
					+ " rawBrightness=" + level.getMaxLocalRawBrightness(pos));
		});
		c.add("get_biome", "Report the biome at the first mob.", args ->
				CapabilityResult.ok(c.anchor().level().getBiome(c.anchor().blockPosition()).getRegisteredName()));
		c.add("get_look_direction", "Report yaw, pitch and look vector of the first mob.", args -> {
			Mob mob = c.anchor();
			Vec3 look = mob.getLookAngle();
			return CapabilityResult.ok(String.format("yaw=%.1f pitch=%.1f look=(%.2f, %.2f, %.2f)",
					mob.getYRot(), mob.getXRot(), look.x, look.y, look.z));
		});
		c.add("get_equipment", "Report equipment of every controlled mob.", args -> {
			StringBuilder out = new StringBuilder();
			for (Mob mob : c.mobs()) {
				out.append(mob.getType().toShortString()).append(": ");
				for (EquipmentSlot slot : EquipmentSlot.values()) {
					ItemStack stack = mob.getItemBySlot(slot);
					out.append(slot.getName()).append('=')
							.append(stack.isEmpty() ? "empty" : stack.getItemName().getString()).append(' ');
				}
				out.append('\n');
			}
			return CapabilityResult.ok(out.toString());
		});
		c.add("get_target", "Report the current attack target of every controlled mob.", args -> {
			StringBuilder out = new StringBuilder();
			for (Mob mob : c.mobs()) {
				LivingEntity target = mob.getTarget();
				out.append(mob.getType().toShortString()).append(": ")
						.append(target == null ? "none" : DemoCapabilityCatalog.describeEntity(target)).append('\n');
			}
			return CapabilityResult.ok(out.toString());
		});
		c.add("get_entities_in_front", "List living entities inside a view cone in front of the first mob.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (2-32), default 12", 2, 32),
						ParameterSpec.optionalInteger("angle", "Half-angle degrees (10-180), default 60", 10, 180)),
				args -> {
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 12;
					double halfAngle = args.get("angle") instanceof Number n ? n.intValue() : 60;
					Vec3 look = c.anchor().getLookAngle().normalize();
					double cosLimit = Math.cos(Math.toRadians(halfAngle));
					List<LivingEntity> list = c.anchor().level().getEntitiesOfClass(LivingEntity.class,
									c.anchor().getBoundingBox().inflate(radius), e -> e.isAlive() && e != c.anchor()).stream()
							.filter(e -> {
								Vec3 dir = new Vec3(e.getX() - c.anchor().getX(), e.getEyeY() - c.anchor().getEyeY(),
										e.getZ() - c.anchor().getZ());
								double len = dir.length();
								return len > 0.001 && dir.dot(look) / len >= cosLimit;
							})
							.sorted(Comparator.comparingDouble(e -> e.distanceToSqr(c.anchor())))
							.limit(10)
							.collect(Collectors.toList());
					if (list.isEmpty()) {
						return CapabilityResult.ok("nothing in front");
					}
					StringBuilder out = new StringBuilder();
					for (LivingEntity e : list) {
						out.append(DemoCapabilityCatalog.describeEntity(e)).append('\n');
					}
					return CapabilityResult.ok(out.toString());
				});
		c.add("get_entity_details", "Get details about an entity by UUID within 64 blocks.",
				List.of(ParameterSpec.text("uuid", "Entity UUID")),
				args -> {
					UUID uuid;
					try {
						uuid = UUID.fromString(DemoCapabilityCatalog.text(args, "uuid"));
					} catch (IllegalArgumentException e) {
						return CapabilityResult.failed("invalid uuid");
					}
					Entity found = c.anchor().level().getEntitiesOfClass(Entity.class,
									c.anchor().getBoundingBox().inflate(64.0), e -> e.getUUID().equals(uuid)).stream()
							.findFirst().orElse(null);
					return found == null ? CapabilityResult.failed("entity not found within 64 blocks")
							: CapabilityResult.ok(DemoCapabilityCatalog.describeEntity(found));
				});
		c.add("get_player_status", "Report the nearest player's health, gamemode and position.", args -> {
			Player player = c.nearestPlayer(c.anchor(), 64.0);
			if (player == null) {
				return CapabilityResult.failed("no player nearby");
			}
			return CapabilityResult.ok(String.format("%s hp=%.1f/%.1f creative=%s pos=(%.1f, %.1f, %.1f)",
					player.getName().getString(), player.getHealth(), player.getMaxHealth(),
					player.isCreative(), player.getX(), player.getY(), player.getZ()));
		});
	}

	private void registerCombat() {
		c.add("attack_nearest_hostile", "Target the nearest hostile mob around the first mob.",
				List.of(ParameterSpec.optionalInteger("radius", "Search radius (4-32), default 16", 4, 32)),
				args -> {
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 16;
					Mob nearest = c.anchor().level().getEntitiesOfClass(Mob.class,
									c.anchor().getBoundingBox().inflate(radius),
									mob -> mob.isAlive() && mob instanceof Enemy && !c.mobs().contains(mob)).stream()
							.min(Comparator.comparingDouble(mob -> mob.distanceToSqr(c.anchor())))
							.orElse(null);
					if (nearest == null) {
						return CapabilityResult.failed("no hostile mob within " + radius);
					}
					for (Mob mob : c.mobs()) {
						mob.setTarget(nearest);
						mob.getNavigation().moveTo(nearest, 1.2);
					}
					return CapabilityResult.ok("targeting " + DemoCapabilityCatalog.describeEntity(nearest));
				});
		c.add("attack_type", "Target the nearest living entity of a type around the first mob.",
				List.of(ParameterSpec.text("type", "Entity type, e.g. sheep"),
						ParameterSpec.optionalInteger("radius", "Search radius (4-32), default 16", 4, 32)),
				args -> {
					String type = DemoCapabilityCatalog.text(args, "type");
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 16;
					LivingEntity nearest = c.anchor().level().getEntitiesOfClass(LivingEntity.class,
									c.anchor().getBoundingBox().inflate(radius),
									e -> e.isAlive() && e != c.anchor() && DemoCapabilityCatalog.describeEntity(e)
											.toLowerCase().contains(type.toLowerCase().replace("minecraft:", ""))).stream()
							.min(Comparator.comparingDouble(e -> e.distanceToSqr(c.anchor())))
							.orElse(null);
					if (nearest == null) {
						return CapabilityResult.failed("no matching entity within " + radius);
					}
					for (Mob mob : c.mobs()) {
						mob.setTarget(nearest);
						mob.getNavigation().moveTo(nearest, 1.2);
					}
					return CapabilityResult.ok("targeting " + DemoCapabilityCatalog.describeEntity(nearest));
				});
		c.add("set_target_nearest_hostile", "Give every controlled mob the nearest hostile mob as target.",
				List.of(ParameterSpec.optionalInteger("radius", "Search radius (4-32), default 16", 4, 32)),
				args -> {
					double radius = args.get("radius") instanceof Number n ? n.intValue() : 16;
					LivingEntity nearest = c.anchor().level().getEntitiesOfClass(Mob.class,
									c.anchor().getBoundingBox().inflate(radius),
									mob -> mob.isAlive() && mob instanceof Enemy && !c.mobs().contains(mob)).stream()
							.min(Comparator.comparingDouble(mob -> mob.distanceToSqr(c.anchor())))
							.map(mob -> (LivingEntity) mob).orElse(null);
					if (nearest == null) {
						return CapabilityResult.failed("no hostile mob within " + radius);
					}
					for (Mob mob : c.mobs()) {
						mob.setTarget(nearest);
					}
					return CapabilityResult.ok("target set to " + DemoCapabilityCatalog.describeEntity(nearest));
				});
		c.add("clear_target", "Clear the attack target of every controlled mob.", args -> {
			for (Mob mob : c.mobs()) {
				mob.setTarget(null);
			}
			return CapabilityResult.ok("targets cleared");
		});
		c.add("stop_attacking", "Clear targets, disable aggressive flag and stop pathfinding.", args -> {
			for (Mob mob : c.mobs()) {
				mob.setTarget(null);
				mob.setAggressive(false);
				mob.getNavigation().stop();
			}
			return CapabilityResult.ok("stopped attacking");
		});
		c.add("chase_target", "Chase the current target of the first mob for some seconds.",
				List.of(ParameterSpec.optionalInteger("seconds", "Seconds to chase (2-60), default 10", 2, 60)),
				args -> {
					LivingEntity target = c.anchor().getTarget();
					if (target == null || !target.isAlive()) {
						return CapabilityResult.failed("no target; set a target first");
					}
					for (Mob mob : c.mobs()) {
						mob.getNavigation().moveTo(target, 1.3);
					}
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 10;
					c.ctx.holdFor(seconds * 20L);
					return CapabilityResult.ok("chasing " + DemoCapabilityCatalog.describeEntity(target)
							+ " for " + seconds + "s");
				});
		c.add("flee_from_target", "Move away from the current target for some seconds.",
				List.of(ParameterSpec.optionalInteger("seconds", "Seconds to flee (2-60), default 10", 2, 60)),
				args -> {
					LivingEntity target = c.anchor().getTarget();
					if (target == null) {
						return CapabilityResult.failed("no target; set a target first");
					}
					double dx = c.anchor().getX() - target.getX();
					double dz = c.anchor().getZ() - target.getZ();
					double len = Math.hypot(dx, dz);
					if (len < 0.001) {
						dx = 1;
						dz = 0;
						len = 1;
					}
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 10;
					c.ctx.holdFor(seconds * 20L);
					return c.moveAll(c.anchor().getX() + dx / len * 12, c.anchor().getY(),
							c.anchor().getZ() + dz / len * 12, 1.5);
				});
		c.add("defend_player", "Target a hostile mob near the nearest player and chase it for some seconds.",
				List.of(ParameterSpec.optionalInteger("seconds", "Seconds to defend (5-60), default 15", 5, 60)),
				args -> {
					Player player = c.nearestPlayer(c.anchor(), 64.0);
					if (player == null) {
						return CapabilityResult.failed("no player nearby");
					}
					Mob hostile = player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(12.0),
									mob -> mob.isAlive() && mob instanceof Enemy && !c.mobs().contains(mob)).stream()
							.min(Comparator.comparingDouble(mob -> mob.distanceToSqr(player)))
							.orElse(null);
					if (hostile == null) {
						return CapabilityResult.failed("no hostile mob near player");
					}
					for (Mob mob : c.mobs()) {
						mob.setTarget(hostile);
						mob.getNavigation().moveTo(hostile, 1.3);
					}
					int seconds = args.get("seconds") instanceof Number n ? n.intValue() : 15;
					c.ctx.holdFor(seconds * 20L);
					return CapabilityResult.ok("defending player against " + DemoCapabilityCatalog.describeEntity(hostile)
							+ " for " + seconds + "s");
				});
		c.add("set_aggressive", "Set the aggressive flag on every controlled mob.",
				List.of(ParameterSpec.bool("enabled", "true to be aggressive")),
				args -> {
					boolean enabled = DemoCapabilityCatalog.flag(args, "enabled", true);
					for (Mob mob : c.mobs()) {
						mob.setAggressive(enabled);
					}
					return CapabilityResult.ok("aggressive=" + enabled);
				});
		c.add("flee_from_nearest_hostile", "Run away from the nearest hostile mob.",
				List.of(ParameterSpec.number("distance", "Distance to run (2-30)", 2, 30)),
				args -> {
					Mob hostile = c.anchor().level().getEntitiesOfClass(Mob.class,
									c.anchor().getBoundingBox().inflate(16.0),
									mob -> mob.isAlive() && mob instanceof Enemy && !c.mobs().contains(mob)).stream()
							.min(Comparator.comparingDouble(mob -> mob.distanceToSqr(c.anchor())))
							.orElse(null);
					if (hostile == null) {
						return CapabilityResult.failed("no hostile mob nearby");
					}
					double distance = DemoCapabilityCatalog.num(args, "distance");
					double dx = c.anchor().getX() - hostile.getX();
					double dz = c.anchor().getZ() - hostile.getZ();
					double len = Math.hypot(dx, dz);
					if (len < 0.001) {
						dx = 1;
						dz = 0;
						len = 1;
					}
					return c.moveAll(c.anchor().getX() + dx / len * distance, c.anchor().getY(),
							c.anchor().getZ() + dz / len * distance, 1.5);
				});
	}

	private void registerWorld() {
		c.add("break_block", "Destroy the block at a world coordinate.",
				List.of(ParameterSpec.number("x", "X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Z", -30_000_000, 30_000_000)),
				args -> c.breakBlock(BlockPos.containing(DemoCapabilityCatalog.num(args, "x"),
						DemoCapabilityCatalog.num(args, "y"), DemoCapabilityCatalog.num(args, "z"))));
		c.add("break_block_below", "Destroy the block directly below the first mob.", args ->
				c.breakBlock(c.anchor().blockPosition().below()));
		c.add("break_block_in_front", "Destroy the block the first mob is facing within a small distance.",
				List.of(ParameterSpec.optionalInteger("distance", "Distance (1-4), default 1", 1, 4)),
				args -> {
					int distance = args.get("distance") instanceof Number n ? n.intValue() : 1;
					return c.breakBlock(c.anchor().blockPosition().relative(c.anchor().getDirection(), distance));
				});
		c.add("open_door", "Open a door or trapdoor at a world coordinate.",
				List.of(ParameterSpec.number("x", "X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Z", -30_000_000, 30_000_000)),
				args -> c.setOpen(BlockPos.containing(DemoCapabilityCatalog.num(args, "x"),
						DemoCapabilityCatalog.num(args, "y"), DemoCapabilityCatalog.num(args, "z")), true));
		c.add("close_door", "Close a door or trapdoor at a world coordinate.",
				List.of(ParameterSpec.number("x", "X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Z", -30_000_000, 30_000_000)),
				args -> c.setOpen(BlockPos.containing(DemoCapabilityCatalog.num(args, "x"),
						DemoCapabilityCatalog.num(args, "y"), DemoCapabilityCatalog.num(args, "z")), false));
		c.add("toggle_door", "Toggle a door or trapdoor at a world coordinate.",
				List.of(ParameterSpec.number("x", "X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Z", -30_000_000, 30_000_000)),
				args -> c.toggleOpen(BlockPos.containing(DemoCapabilityCatalog.num(args, "x"),
						DemoCapabilityCatalog.num(args, "y"), DemoCapabilityCatalog.num(args, "z"))));
		c.add("open_nearest_door", "Open the nearest door or trapdoor within a radius.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (1-8), default 4", 1, 8)),
				args -> c.nearestDoor(args, true));
		c.add("close_nearest_door", "Close the nearest door or trapdoor within a radius.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (1-8), default 4", 1, 8)),
				args -> c.nearestDoor(args, false));
		c.add("toggle_nearest_door", "Toggle the nearest door or trapdoor within a radius.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (1-8), default 4", 1, 8)),
				args -> c.nearestDoor(args, null));
		c.add("press_button", "Press a button at a world coordinate (sets powered=true).",
				List.of(ParameterSpec.number("x", "X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Z", -30_000_000, 30_000_000)),
				args -> c.setPowered(BlockPos.containing(DemoCapabilityCatalog.num(args, "x"),
						DemoCapabilityCatalog.num(args, "y"), DemoCapabilityCatalog.num(args, "z")), true));
		c.add("toggle_powered_block", "Toggle the powered property of a block (button, lever, door...).",
				List.of(ParameterSpec.number("x", "X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Z", -30_000_000, 30_000_000)),
				args -> c.togglePowered(BlockPos.containing(DemoCapabilityCatalog.num(args, "x"),
						DemoCapabilityCatalog.num(args, "y"), DemoCapabilityCatalog.num(args, "z"))));
		c.add("play_sound",
				"Make every controlled mob play a sound: hurt, levelup, yes, no, explode, swim, splash, burn or extinguish.",
				List.of(ParameterSpec.text("kind", "Sound kind")),
				args -> {
					SoundEvent sound = switch (DemoCapabilityCatalog.text(args, "kind").toLowerCase()) {
						case "hurt" -> SoundEvents.GENERIC_HURT;
						case "levelup" -> SoundEvents.PLAYER_LEVELUP;
						case "yes" -> SoundEvents.VILLAGER_YES;
						case "no" -> SoundEvents.VILLAGER_NO;
						case "explode" -> SoundEvents.GENERIC_BIG_FALL;
						case "swim" -> SoundEvents.GENERIC_SWIM;
						case "splash" -> SoundEvents.GENERIC_SPLASH;
						case "burn" -> SoundEvents.GENERIC_BURN;
						case "extinguish" -> SoundEvents.GENERIC_EXTINGUISH_FIRE;
						default -> null;
					};
					if (sound == null) {
						return CapabilityResult.failed("unknown sound kind");
					}
					for (Mob mob : c.mobs()) {
						mob.playSound(sound, 1.0f, 1.0f);
					}
					return CapabilityResult.ok("played " + DemoCapabilityCatalog.text(args, "kind"));
				});
		c.add("spawn_particles",
				"Spawn particles at every controlled mob: heart, happy, crit, smoke, flame or note.",
				List.of(ParameterSpec.text("kind", "Particle kind")),
				args -> {
					SimpleParticleType type = switch (DemoCapabilityCatalog.text(args, "kind").toLowerCase()) {
						case "heart" -> ParticleTypes.HEART;
						case "happy" -> ParticleTypes.HAPPY_VILLAGER;
						case "crit" -> ParticleTypes.CRIT;
						case "smoke" -> ParticleTypes.SMOKE;
						case "flame" -> ParticleTypes.FLAME;
						case "note" -> ParticleTypes.NOTE;
						default -> null;
					};
					if (type == null) {
						return CapabilityResult.failed("unknown particle kind");
					}
					ServerLevel level = DemoCapabilityCatalog.serverLevel(c.anchor());
					if (level == null) {
						return CapabilityResult.failed("not a server level");
					}
					for (Mob mob : c.mobs()) {
						level.sendParticles(type, mob.getX(), mob.getY() + 1.0, mob.getZ(), 8, 0.4, 0.4, 0.4, 0.02);
					}
					return CapabilityResult.ok("spawned " + DemoCapabilityCatalog.text(args, "kind") + " particles");
				});
		c.add("spawn_heart_particles", "Spawn heart particles at every controlled mob.", args -> {
			ServerLevel level = DemoCapabilityCatalog.serverLevel(c.anchor());
			if (level == null) {
				return CapabilityResult.failed("not a server level");
			}
			for (Mob mob : c.mobs()) {
				level.sendParticles(ParticleTypes.HEART, mob.getX(), mob.getY() + 1.2, mob.getZ(), 6, 0.3, 0.3, 0.3, 0.02);
			}
			return CapabilityResult.ok("hearts spawned");
		});
		c.add("spawn_happy_particles", "Spawn happy villager particles at every controlled mob.", args -> {
			ServerLevel level = DemoCapabilityCatalog.serverLevel(c.anchor());
			if (level == null) {
				return CapabilityResult.failed("not a server level");
			}
			for (Mob mob : c.mobs()) {
				level.sendParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getY() + 1.0, mob.getZ(), 8, 0.4, 0.4, 0.4, 0.02);
			}
			return CapabilityResult.ok("happy particles spawned");
		});
		c.add("break_nearest_logs", "Break nearby log blocks (within a radius) and count how many were broken.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (1-6), default 3", 1, 6),
						ParameterSpec.optionalInteger("count", "Max logs to break (1-20), default 4", 1, 20)),
				args -> {
					int radius = args.get("radius") instanceof Number n ? n.intValue() : 3;
					int count = args.get("count") instanceof Number n ? n.intValue() : 4;
					return c.breakBlocksMatching(BlockTags.LOGS, radius, count);
				});
		c.add("break_nearest_leaves", "Break nearby leaf blocks (within a radius) and count how many were broken.",
				List.of(ParameterSpec.optionalInteger("radius", "Radius (1-6), default 3", 1, 6),
						ParameterSpec.optionalInteger("count", "Max leaves to break (1-20), default 6", 1, 20)),
				args -> {
					int radius = args.get("radius") instanceof Number n ? n.intValue() : 3;
					int count = args.get("count") instanceof Number n ? n.intValue() : 6;
					return c.breakBlocksMatching(BlockTags.LEAVES, radius, count);
				});
		c.add("extinguish_fire_at", "Remove fire at a world coordinate.",
				List.of(ParameterSpec.number("x", "X", -30_000_000, 30_000_000),
						ParameterSpec.number("y", "Y", -30_000_000, 30_000_000),
						ParameterSpec.number("z", "Z", -30_000_000, 30_000_000)),
				args -> {
					BlockPos pos = BlockPos.containing(DemoCapabilityCatalog.num(args, "x"),
							DemoCapabilityCatalog.num(args, "y"), DemoCapabilityCatalog.num(args, "z"));
					BlockState state = c.anchor().level().getBlockState(pos);
					if (!state.is(BlockTags.FIRE)) {
						return CapabilityResult.failed("no fire at that position");
					}
					c.anchor().level().destroyBlock(pos, false, c.anchor(), 3);
					return CapabilityResult.ok("fire extinguished");
				});
	}
}
