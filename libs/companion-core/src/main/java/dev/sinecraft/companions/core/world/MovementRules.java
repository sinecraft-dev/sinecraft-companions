package dev.sinecraft.companions.core.world;

import dev.sinecraft.companions.core.Position;

import java.util.Objects;
import java.util.Optional;

/** Pure movement helpers shared by following, patrolling and other companion behaviors. */
public final class MovementRules {
	private MovementRules() {
	}

	/**
	 * Limits a single move so that it does not travel further than {@code maxDistance} from
	 * {@code from}. Returns {@code to} unchanged when it is already within range.
	 */
	public static Position clampStep(Position from, Position to, double maxDistance) {
		Objects.requireNonNull(from, "from");
		Objects.requireNonNull(to, "to");
		if (!(maxDistance > 0.0)) {
			return from;
		}
		double distance = from.distanceTo(to);
		if (distance <= maxDistance || distance == 0.0) {
			return to;
		}
		double scale = maxDistance / distance;
		return new Position(
				from.x() + (to.x() - from.x()) * scale,
				from.y() + (to.y() - from.y()) * scale,
				from.z() + (to.z() - from.z()) * scale);
	}

	/**
	 * Computes the next position when moving towards {@code target} at {@code speed} per tick,
	 * stopping once within {@code stopDistance}. Returns an empty optional when the companion has
	 * already arrived and should not move.
	 */
	public static Optional<Position> stepToward(Position from, Position target, double speed, double stopDistance) {
		Objects.requireNonNull(from, "from");
		Objects.requireNonNull(target, "target");
		if (!(speed > 0.0)) {
			return Optional.empty();
		}
		double distance = from.distanceTo(target);
		if (distance <= stopDistance) {
			return Optional.empty();
		}
		double step = Math.min(speed, distance - stopDistance);
		return Optional.of(clampStep(from, target, step));
	}
}
