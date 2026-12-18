package dev.sinecraft.companions.entityai.fabric;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * Drives one living entity toward the nearest player without a model call: mobs use vanilla path navigation,
 * other living entities get a horizontal velocity nudge.
 */
final class DirectApproach {
	private static final long REPATH_INTERVAL_TICKS = 10;
	private static final double PLAYER_RANGE = 64.0;
	private static final double MOVE_SPEED = 1.1;
	private static final double STOP_DISTANCE_MIN = 1.6;
	private static final double STOP_DISTANCE_STEP = 0.4;
	private static final int STOP_DISTANCE_SLOTS = 4;
	private static final double PUSH_SPEED = 0.3;

	private final LivingEntity entity;
	private final double stopDistance;
	private long nextPathTick;

	DirectApproach(LivingEntity entity) {
		this.entity = entity;
		this.stopDistance = STOP_DISTANCE_MIN
				+ STOP_DISTANCE_STEP * Math.floorMod(entity.getUUID().getLeastSignificantBits(), STOP_DISTANCE_SLOTS);
	}

	LivingEntity entity() {
		return entity;
	}

	/** Advances one tick; returns false when the entity is gone or dead so the host can drop it. */
	boolean tick(long gameTick) {
		if (entity.isRemoved() || !entity.isAlive()) {
			return false;
		}
		Player player = nearestPlayer();
		if (player == null) {
			stopMoving();
			return true;
		}
		double distanceSq = entity.distanceToSqr(player);
		if (entity instanceof Mob mob) {
			mob.getLookControl().setLookAt(player.getX(), player.getY() + 1.2, player.getZ());
			if (distanceSq <= stopDistance * stopDistance) {
				if (!mob.getNavigation().isDone()) {
					mob.getNavigation().stop();
				}
			} else if (gameTick >= nextPathTick) {
				mob.getNavigation().moveTo(player.getX(), player.getY(), player.getZ(), MOVE_SPEED);
				nextPathTick = gameTick + REPATH_INTERVAL_TICKS;
			}
			return true;
		}
		pushToward(player, distanceSq);
		return true;
	}

	/** Stops any navigation this unit started. */
	void stop() {
		stopMoving();
	}

	private void pushToward(Player player, double distanceSq) {
		if (distanceSq <= stopDistance * stopDistance) {
			return;
		}
		double dx = player.getX() - entity.getX();
		double dz = player.getZ() - entity.getZ();
		double horizontal = Math.sqrt(dx * dx + dz * dz);
		if (horizontal < 1.0E-4) {
			return;
		}
		if (entity.onGround()) {
			entity.setDeltaMovement(dx / horizontal * PUSH_SPEED, entity.getDeltaMovement().y,
					dz / horizontal * PUSH_SPEED);
			entity.syncVelocity = true;
		}
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx))) - 90.0F;
		entity.setYRot(yaw);
		entity.setYHeadRot(yaw);
	}

	private void stopMoving() {
		if (entity instanceof Mob mob && !mob.getNavigation().isDone()) {
			mob.getNavigation().stop();
		}
	}

	private Player nearestPlayer() {
		AABB area = entity.getBoundingBox().inflate(PLAYER_RANGE);
		Player nearest = null;
		double best = Double.MAX_VALUE;
		for (Player candidate : entity.level().getEntitiesOfClass(Player.class, area,
				player -> player.isAlive() && !player.isSpectator())) {
			double distanceSq = entity.distanceToSqr(candidate);
			if (distanceSq < best) {
				best = distanceSq;
				nearest = candidate;
			}
		}
		return nearest;
	}
}
