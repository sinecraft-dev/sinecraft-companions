package dev.sinecraft.companions.entityai.worldmemory;

import dev.sinecraft.companions.entityai.worldmemory.WorldMemory.Entity;
import dev.sinecraft.companions.entityai.worldmemory.WorldMemory.EntityId;
import dev.sinecraft.companions.entityai.worldmemory.WorldMemory.PathNode;
import dev.sinecraft.companions.entityai.worldmemory.WorldMemory.SniffResult;
import dev.sinecraft.companions.entityai.worldmemory.WorldMemory.Vec3d;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldMemoryTest {

	private static final EntityId RABBIT = new EntityId(1);
	private static final EntityId WOLF = new EntityId(2);
	private static final EntityId ZOMBIE = new EntityId(3);

	@Test
	void recordWritesBothStores() {
		WorldMemory memory = new WorldMemory();
		Vec3d pos = new Vec3d(1.0, 64.0, 2.0);
		memory.record(RABBIT, "minecraft:rabbit", 10, pos);

		List<Entity> atPosition = memory.queryByPosition(pos);
		assertEquals(1, atPosition.size());
		assertEquals(RABBIT, atPosition.get(0).id());

		memory.sniff(pos);
		Deque<PathNode> path = memory.queryByEntity(RABBIT);
		assertEquals(1, path.size());
		assertEquals(10, path.getFirst().tick());
		assertEquals(pos, path.getFirst().pos());
	}

	@Test
	void positionQueryReturnsEntitiesAtThatTick() {
		WorldMemory memory = new WorldMemory();
		Vec3d pos = new Vec3d(0.0, 0.0, 0.0);
		memory.record(RABBIT, "minecraft:rabbit", 10, pos);
		memory.record(WOLF, "minecraft:wolf", 11, pos);
		memory.record(RABBIT, "minecraft:rabbit", 10, pos);

		List<Entity> atPosition = memory.queryByPosition(pos);
		assertEquals(2, atPosition.size());
		assertTrue(atPosition.stream().anyMatch(entity -> entity.id().equals(RABBIT)));
		assertTrue(atPosition.stream().anyMatch(entity -> entity.id().equals(WOLF)));
	}

	@Test
	void twoExactPositionsInOneCellShareTheCellEntry() {
		WorldMemory memory = new WorldMemory();
		memory.record(RABBIT, "minecraft:rabbit", 10, new Vec3d(0.2, 0.2, 0.2));
		memory.record(WOLF, "minecraft:wolf", 10, new Vec3d(0.7, 0.7, 0.7));

		List<Entity> atPosition = memory.queryByPosition(new Vec3d(0.5, 0.5, 0.5));
		assertEquals(2, atPosition.size());
		assertTrue(atPosition.stream().anyMatch(entity -> entity.id().equals(RABBIT)));
		assertTrue(atPosition.stream().anyMatch(entity -> entity.id().equals(WOLF)));
	}

	@Test
	void positionOnCellBorderLandsInLowerCell() {
		WorldMemory memory = new WorldMemory();
		memory.record(RABBIT, "minecraft:rabbit", 10, new Vec3d(0.99, 0.0, 0.0));

		assertTrue(memory.queryByPosition(new Vec3d(1.0, 0.0, 0.0)).isEmpty());
		List<Entity> lowerCell = memory.queryByPosition(new Vec3d(0.0, 0.0, 0.0));
		assertEquals(1, lowerCell.size());
		assertEquals(RABBIT, lowerCell.get(0).id());
	}

	@Test
	void nodeLimitEvictsOnlyTheOldestNode() {
		WorldMemory memory = new WorldMemory(100_000, 3, 20, 16.0, 1.0);
		Vec3d p0 = new Vec3d(0.0, 0.0, 0.0);
		Vec3d p1 = new Vec3d(1.0, 0.0, 0.0);
		Vec3d p2 = new Vec3d(2.0, 0.0, 0.0);
		Vec3d p3 = new Vec3d(3.0, 0.0, 0.0);
		memory.record(RABBIT, "minecraft:rabbit", 1, p0);
		memory.record(RABBIT, "minecraft:rabbit", 2, p1);
		memory.record(RABBIT, "minecraft:rabbit", 3, p2);
		memory.record(RABBIT, "minecraft:rabbit", 4, p3);

		memory.sniff(p3);
		Deque<PathNode> path = memory.queryByEntity(RABBIT);
		assertEquals(3, path.size());
		assertEquals(2, path.getFirst().tick());
		assertEquals(4, path.getLast().tick());
	}

	@Test
	void expiredTimestampIsRemovedWhileLongPathIsKept() {
		WorldMemory memory = new WorldMemory(50, 1_000, 20, 16.0, 1.0);
		Vec3d old = new Vec3d(0.0, 0.0, 0.0);
		Vec3d later = new Vec3d(10.0, 0.0, 0.0);
		memory.record(RABBIT, "minecraft:rabbit", 0, old);
		for (long tick = 50; tick <= 100; tick++) {
			memory.record(WOLF, "minecraft:wolf", tick, later);
		}
		memory.expire(100);

		assertTrue(memory.queryByPosition(old).isEmpty());
		memory.sniff(later);
		Deque<PathNode> wolfPath = memory.queryByEntity(WOLF);
		assertEquals(51, wolfPath.size());
	}

	@Test
	void directByEntityQueryWithoutSniffIsRefused() {
		WorldMemory memory = new WorldMemory();
		memory.record(RABBIT, "minecraft:rabbit", 10, new Vec3d(0.0, 0.0, 0.0));
		assertThrows(IllegalArgumentException.class, () -> memory.queryByEntity(RABBIT));
	}

	@Test
	void sniffFindsInsideRadiusAndMissesOutside() {
		WorldMemory memory = new WorldMemory();
		memory.record(RABBIT, "minecraft:rabbit", 10, new Vec3d(4.0, 0.0, 0.0));
		memory.record(ZOMBIE, "minecraft:zombie", 10, new Vec3d(30.0, 0.0, 0.0));

		SniffResult result = memory.sniff(new Vec3d(0.0, 0.0, 0.0), 16.0);
		assertEquals(1, result.entities().size());
		assertEquals(RABBIT, result.entities().get(0).id());
	}

	@Test
	void sniffDoesNotDependOnExactPositionMatch() {
		WorldMemory memory = new WorldMemory();
		memory.record(RABBIT, "minecraft:rabbit", 10, new Vec3d(0.3, 0.3, 0.3));

		SniffResult result = memory.sniff(new Vec3d(0.0, 0.0, 0.0), 16.0);
		assertEquals(1, result.entities().size());
		assertEquals(RABBIT, result.entities().get(0).id());

		List<Entity> otherSpot = memory.queryByPosition(new Vec3d(0.8, 0.8, 0.8));
		assertEquals(1, otherSpot.size());
	}

	@Test
	void sniffThenByEntityQueryReturnsPathOnlyForSniffedId() {
		WorldMemory memory = new WorldMemory();
		Vec3d pos = new Vec3d(0.0, 0.0, 0.0);
		memory.record(RABBIT, "minecraft:rabbit", 10, pos);
		memory.record(ZOMBIE, "minecraft:zombie", 10, new Vec3d(100.0, 0.0, 100.0));

		SniffResult result = memory.sniff(pos);
		assertEquals(1, result.entities().size());
		assertEquals(RABBIT, result.entities().get(0).id());

		Deque<PathNode> rabbitPath = memory.queryByEntity(RABBIT);
		assertEquals(1, rabbitPath.size());
		assertThrows(IllegalArgumentException.class, () -> memory.queryByEntity(ZOMBIE));
	}

	@Test
	void removedEntityLosesItsPath() {
		WorldMemory memory = new WorldMemory();
		Vec3d pos = new Vec3d(0.0, 0.0, 0.0);
		memory.record(RABBIT, "minecraft:rabbit", 10, pos);
		memory.record(WOLF, "minecraft:wolf", 11, pos);

		memory.removeEntity(RABBIT);

		List<Entity> atPosition = memory.queryByPosition(pos);
		assertEquals(1, atPosition.size());
		assertEquals(WOLF, atPosition.get(0).id());

		memory.sniff(pos);
		assertThrows(IllegalArgumentException.class, () -> memory.queryByEntity(RABBIT));
		Deque<PathNode> wolfPath = memory.queryByEntity(WOLF);
		assertEquals(1, wolfPath.size());
	}
}
