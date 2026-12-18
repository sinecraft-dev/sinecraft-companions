package dev.sinecraft.companions.entityai.worldmemory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;

/**
 * Shared and neutral world memory: a position index that answers which entities were at a position at a
 * tick, and one bounded history path per collected entity. It is independent of the per-entity memory,
 * makes no decision, and is read-only for every reader. Only its own collection and invalidation write.
 */
public final class WorldMemory {

	/** Exact entity position with double precision, the same precision vanilla uses for an entity. */
	public record Vec3d(double x, double y, double z) {
	}

	/** Identifies one collected entity. */
	public record EntityId(long value) {
	}

	/** One sampled position of an entity. Path storage keeps the exact position; it is not quantized. */
	public record PathNode(long tick, Vec3d pos) {
	}

	/** An entity that was present at a position. */
	public record Entity(EntityId id, String type) {
	}

	/** The entities that were at one cell at one tick. */
	public record Timestamp(long tick, List<Entity> entitys) {
	}

	/**
	 * Grid cell that contains a position. The position index keys cells, not exact double positions:
	 * several timestamps can share one cell, and records in the same cell share one entry.
	 */
	public record Cell(long x, long y, long z) {
	}

	/**
	 * Result of one range sniff. It holds the entity ids the sniff returned, so a history path can be
	 * aggregated only for an id this sniff found.
	 */
	public static final class SniffResult {
		private final Set<EntityId> foundIds;
		private final List<Entity> entities;

		private SniffResult(Set<EntityId> foundIds, List<Entity> entities) {
			this.foundIds = foundIds;
			this.entities = entities;
		}

		/** Entities this sniff returned, deduplicated by id and kept in collection order. */
		public List<Entity> entities() {
			return List.copyOf(entities);
		}

		private boolean contains(EntityId id) {
			return foundIds.contains(id);
		}
	}

	/**
	 * Time window in ticks: a timestamp older than the window leaves the position index on cleanup.
	 * Example value 240000 ticks (10 days) pending the capacity and window row C-005.
	 */
	private final long windowTicks;
	/**
	 * Maximum position nodes kept in one history path; a full path evicts only its oldest node.
	 * Example value 1000 nodes pending the capacity and window row C-005.
	 */
	private final int pathCapacity;
	/**
	 * Tick interval at which the collection provider samples an entity. World Memory stores every
	 * record handed to it; the interval itself is pending the capacity and window row C-005.
	 */
	private final long sampleIntervalTicks;
	/**
	 * Range radius in blocks used by a sniff that takes no explicit radius.
	 * Example value 16 blocks pending the sniff range row C-007.
	 */
	private final double sniffRadius;
	/**
	 * Cell size in blocks on every axis: one cell covers a cube of this side length.
	 * Example value 1.0 blocks pending the capacity and window row C-005.
	 */
	private final double cellSize;

	/** Cell to the timestamps of the entities that were there. */
	private final Map<Cell, Queue<Timestamp>> positionIndex = new HashMap<>();
	/** Entity to its history path. */
	private final Map<EntityId, Deque<PathNode>> entityPaths = new HashMap<>();
	/** Last sniff performed on this memory; the by-entity read is authorized against it. */
	private SniffResult lastSniff;

	public WorldMemory() {
		this(240_000, 1_000, 20, 16.0, 1.0);
	}

	public WorldMemory(long windowTicks, int pathCapacity, long sampleIntervalTicks, double sniffRadius,
			double cellSize) {
		if (windowTicks < 1) {
			throw new IllegalArgumentException("windowTicks must be >= 1");
		}
		if (pathCapacity < 1) {
			throw new IllegalArgumentException("pathCapacity must be >= 1");
		}
		if (sampleIntervalTicks < 1) {
			throw new IllegalArgumentException("sampleIntervalTicks must be >= 1");
		}
		if (sniffRadius < 0) {
			throw new IllegalArgumentException("sniffRadius must be >= 0");
		}
		if (cellSize < 1.0) {
			throw new IllegalArgumentException("cellSize must be >= 1.0");
		}
		this.windowTicks = windowTicks;
		this.pathCapacity = pathCapacity;
		this.sampleIntervalTicks = sampleIntervalTicks;
		this.sniffRadius = sniffRadius;
		this.cellSize = cellSize;
	}

	/**
	 * Records that an entity passed one position at one tick and writes both stores.
	 *
	 * @param entityId entity that was present; required
	 * @param type     entity type, for example the vanilla entity id; required and non-blank
	 * @param tick     tick the entity was at the position
	 * @param pos      exact double-precision position; required
	 */
	public synchronized void record(EntityId entityId, String type, long tick, Vec3d pos) {
		Objects.requireNonNull(entityId, "entityId");
		Objects.requireNonNull(type, "type");
		Objects.requireNonNull(pos, "pos");
		if (type.isBlank()) {
			throw new IllegalArgumentException("type is required");
		}
		Entity entity = new Entity(entityId, type);
		Cell cell = cellOf(pos);

		Queue<Timestamp> queue = positionIndex.computeIfAbsent(cell, ignored -> new ArrayDeque<>());
		Timestamp stamp = null;
		for (Timestamp candidate : queue) {
			if (candidate.tick() == tick) {
				stamp = candidate;
				break;
			}
		}
		if (stamp == null) {
			List<Entity> entitys = new ArrayList<>();
			entitys.add(entity);
			stamp = new Timestamp(tick, entitys);
			queue.add(stamp);
		} else if (!stamp.entitys().contains(entity)) {
			stamp.entitys().add(entity);
		}

		Deque<PathNode> path = entityPaths.computeIfAbsent(entityId, ignored -> new ArrayDeque<>());
		path.addLast(new PathNode(tick, pos));
		while (path.size() > pathCapacity) {
			path.removeFirst();
		}

		expire(tick);
	}

	/**
	 * Removes timestamps outside the time window. Entity paths are bounded by node count only; this
	 * cleanup does not look at how long any entity path is.
	 *
	 * @param nowTick current tick used as the edge of the window
	 */
	public synchronized void expire(long nowTick) {
		long oldestAllowed = nowTick - windowTicks;
		Iterator<Map.Entry<Cell, Queue<Timestamp>>> entries = positionIndex.entrySet().iterator();
		while (entries.hasNext()) {
			Map.Entry<Cell, Queue<Timestamp>> entry = entries.next();
			entry.getValue().removeIf(stamp -> stamp.tick() < oldestAllowed);
			if (entry.getValue().isEmpty()) {
				entries.remove();
			}
		}
	}

	/**
	 * Drops the whole path of a removed entity and scrubs its entries from the position index.
	 *
	 * @param entityId entity that died or vanished; required
	 */
	public synchronized void removeEntity(EntityId entityId) {
		Objects.requireNonNull(entityId, "entityId");
		entityPaths.remove(entityId);
		Iterator<Map.Entry<Cell, Queue<Timestamp>>> entries = positionIndex.entrySet().iterator();
		while (entries.hasNext()) {
			Map.Entry<Cell, Queue<Timestamp>> entry = entries.next();
			entry.getValue().removeIf(stamp -> stamp.entitys().removeIf(entity -> entity.id().equals(entityId)));
			if (entry.getValue().isEmpty()) {
				entries.remove();
			}
		}
	}

	/**
	 * Returns the entities recorded at the cell that contains {@code pos}, across every still-valid
	 * timestamp. Two exact positions in the same cell share this entry.
	 *
	 * @param pos exact double-precision position; required
	 * @return entities at the position, empty when nothing valid is stored there
	 */
	public synchronized List<Entity> queryByPosition(Vec3d pos) {
		Objects.requireNonNull(pos, "pos");
		Queue<Timestamp> queue = positionIndex.get(cellOf(pos));
		if (queue == null) {
			return List.of();
		}
		List<Entity> result = new ArrayList<>();
		for (Timestamp stamp : queue) {
			result.addAll(stamp.entitys());
		}
		return List.copyOf(result);
	}

	/**
	 * Range sniff around the configured sniff radius. Returns the entities recorded in cells whose
	 * center is within the radius plus half a cell diagonal, and authorizes their ids for the by-entity
	 * read.
	 *
	 * @param center sniff center; required
	 * @return sniff result carrying the entities found in range
	 */
	public SniffResult sniff(Vec3d center) {
		return sniff(center, sniffRadius);
	}

	/**
	 * Range sniff around an explicit radius. Only cells in the range AABB are visited; a cell farther
	 * than the radius plus half a cell diagonal from the center is skipped, so a position on a cell
	 * border still counts. The key granularity is open in confirmation row C-008.
	 *
	 * @param center sniff center; required
	 * @param radius range radius in blocks, must be >= 0
	 * @return sniff result carrying the entities found in range
	 */
	public synchronized SniffResult sniff(Vec3d center, double radius) {
		Objects.requireNonNull(center, "center");
		if (radius < 0) {
			throw new IllegalArgumentException("radius must be >= 0");
		}
		Set<EntityId> foundIds = new HashSet<>();
		List<Entity> entities = new ArrayList<>();
		double halfDiagonal = cellSize * Math.sqrt(3.0) / 2.0;
		double reachSquared = (radius + halfDiagonal) * (radius + halfDiagonal);
		long minX = (long) Math.floor((center.x() - radius) / cellSize);
		long maxX = (long) Math.floor((center.x() + radius) / cellSize);
		long minY = (long) Math.floor((center.y() - radius) / cellSize);
		long maxY = (long) Math.floor((center.y() + radius) / cellSize);
		long minZ = (long) Math.floor((center.z() - radius) / cellSize);
		long maxZ = (long) Math.floor((center.z() + radius) / cellSize);
		for (long x = minX; x <= maxX; x++) {
			for (long y = minY; y <= maxY; y++) {
				for (long z = minZ; z <= maxZ; z++) {
					Cell cell = new Cell(x, y, z);
					Queue<Timestamp> queue = positionIndex.get(cell);
					if (queue == null) {
						continue;
					}
					if (distanceSquared(center, centerOf(cell)) > reachSquared) {
						continue;
					}
					for (Timestamp stamp : queue) {
						for (Entity entity : stamp.entitys()) {
							if (foundIds.add(entity.id())) {
								entities.add(entity);
							}
						}
					}
				}
			}
		}
		lastSniff = new SniffResult(foundIds, entities);
		return lastSniff;
	}

	/**
	 * Returns the history path of one entity. The id must have been returned by the last sniff on this
	 * memory; a direct by-entity read without a sniff is refused, and a path of a removed entity is empty.
	 *
	 * @param entityId entity whose path is requested; required
	 * @return copied history path, oldest first
	 * @throws IllegalArgumentException when the id was not returned by a sniff
	 */
	public synchronized Deque<PathNode> queryByEntity(EntityId entityId) {
		Objects.requireNonNull(entityId, "entityId");
		if (lastSniff == null || !lastSniff.contains(entityId)) {
			throw new IllegalArgumentException("entity id was not returned by a sniff: " + entityId);
		}
		Deque<PathNode> path = entityPaths.get(entityId);
		return path == null ? new ArrayDeque<>() : new ArrayDeque<>(path);
	}

	/** Returns the tick interval at which the collection provider samples an entity. */
	public long sampleIntervalTicks() {
		return sampleIntervalTicks;
	}

	private Cell cellOf(Vec3d pos) {
		return new Cell((long) Math.floor(pos.x() / cellSize),
				(long) Math.floor(pos.y() / cellSize),
				(long) Math.floor(pos.z() / cellSize));
	}

	private Vec3d centerOf(Cell cell) {
		return new Vec3d((cell.x() + 0.5) * cellSize, (cell.y() + 0.5) * cellSize, (cell.z() + 0.5) * cellSize);
	}

	private static double distanceSquared(Vec3d a, Vec3d b) {
		double dx = a.x() - b.x();
		double dy = a.y() - b.y();
		double dz = a.z() - b.z();
		return dx * dx + dy * dy + dz * dz;
	}
}
