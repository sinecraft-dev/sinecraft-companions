package dev.sinecraft.companions.core;

/**
 * Immutable, Minecraft-independent position used by the shared rules and arbitration code.
 * <p>
 * Values use the same coordinate space as Minecraft entity positions: block cells occupy the
 * unit cube starting at integer coordinates and an entity's feet sit at {@code y}.
 */
public record Position(double x, double y, double z) {
	public static final Position ORIGIN = new Position(0.0, 0.0, 0.0);

	public Position offset(double dx, double dy, double dz) {
		return new Position(x + dx, y + dy, z + dz);
	}

	public Position above() {
		return new Position(x, y + 1.0, z);
	}

	public Position below() {
		return new Position(x, y - 1.0, z);
	}

	public Position withY(double newY) {
		return new Position(x, newY, z);
	}

	public double squaredDistanceTo(Position other) {
		double dx = x - other.x;
		double dy = y - other.y;
		double dz = z - other.z;
		return dx * dx + dy * dy + dz * dz;
	}

	public double distanceTo(Position other) {
		return Math.sqrt(squaredDistanceTo(other));
	}

	public double horizontalSquaredDistanceTo(Position other) {
		double dx = x - other.x;
		double dz = z - other.z;
		return dx * dx + dz * dz;
	}

	public double horizontalDistanceTo(Position other) {
		return Math.sqrt(horizontalSquaredDistanceTo(other));
	}

	/** Position of the block cell containing this point, aligned to the cell minimum corner. */
	public Position blockPosition() {
		return new Position(Math.floor(x), Math.floor(y), Math.floor(z));
	}
}
