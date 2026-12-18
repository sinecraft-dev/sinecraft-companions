package dev.sinecraft.companions.core.world;

import dev.sinecraft.companions.core.Position;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SafetyRulesTest {
	private final GridWorld world = new GridWorld();

	@Test
	void openWorldPositionIsSafe() {
		Position position = new Position(0.0, 64.0, 0.0);
		assertTrue(SafetyRules.isSafeStanding(world, position));
	}

	@Test
	void hazardAtFeetOrHeadIsUnsafe() {
		Position position = new Position(0.0, 64.0, 0.0);
		world.hazard(new Position(0.0, 64.0, 0.0));
		assertFalse(SafetyRules.isSafeStanding(world, position));

		world.hazardAt.clear();
		world.hazard(new Position(0.0, 65.0, 0.0));
		assertFalse(SafetyRules.isSafeStanding(world, position));
	}

	@Test
	void missingFloorOrBlockedHeadIsUnsafe() {
		Position position = new Position(0.0, 64.0, 0.0);
		world.noFloor(new Position(0.0, 64.0, 0.0));
		assertFalse(SafetyRules.isSafeStanding(world, position));

		world.floorless.clear();
		world.blocked(new Position(0.0, 65.0, 0.0));
		assertFalse(SafetyRules.isSafeStanding(world, position));
	}

	@Test
	void unloadedPositionIsUnsafe() {
		world.unload(new Position(0.0, 64.0, 0.0));
		assertFalse(SafetyRules.isSafeStanding(world, new Position(0.0, 64.0, 0.0)));
	}

	@Test
	void findsSafePositionOneBlockUpWhenTheCurrentColumnIsHazardous() {
		Position origin = new Position(0.0, 64.0, 0.0);
		world.hazard(origin);

		Optional<Position> result = SafetyRules.findSafeStandingNear(world, origin, 2, 1);

		assertEquals(Optional.of(new Position(0.0, 65.0, 0.0)), result);
	}

	@Test
	void findsNearestHorizontalRingWhenVerticalSearchIsDisabled() {
		Position origin = new Position(0.0, 64.0, 0.0);
		world.hazard(origin);

		Optional<Position> result = SafetyRules.findSafeStandingNear(world, origin, 2, 0);

		assertEquals(Optional.of(new Position(-1.0, 64.0, -1.0)), result);
	}

	@Test
	void prefersUpBeforeDownWithinARing() {
		Position origin = new Position(0.0, 64.0, 0.0);
		world.noFloor(origin);

		Optional<Position> result = SafetyRules.findSafeStandingNear(world, origin, 0, 1);

		assertEquals(Optional.of(new Position(0.0, 65.0, 0.0)), result);
	}

	@Test
	void fallsBackToDownWhenUpIsUnsafe() {
		Position origin = new Position(0.0, 64.0, 0.0);
		world.noFloor(origin);
		world.noFloor(new Position(0.0, 65.0, 0.0));

		Optional<Position> result = SafetyRules.findSafeStandingNear(world, origin, 0, 1);

		assertEquals(Optional.of(new Position(0.0, 63.0, 0.0)), result);
	}

	@Test
	void returnsEmptyWhenNoSafePositionExistsInRadius() {
		Position origin = new Position(0.0, 64.0, 0.0);
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				world.hazard(new Position(x, 64.0, z));
			}
		}

		assertTrue(SafetyRules.findSafeStandingNear(world, origin, 1, 0).isEmpty());
	}

	@Test
	void safeStandingTargetKeepsSafeDestination() {
		Position desired = new Position(4.0, 64.0, 2.0);
		assertEquals(Optional.of(desired), SafetyRules.safeStandingTarget(world, desired));
	}

	@Test
	void safeStandingTargetRedirectsUnsafeDestinationToNearestSafeSpot() {
		Position desired = new Position(4.0, 64.0, 2.0);
		world.hazard(desired);

		Optional<Position> result = SafetyRules.safeStandingTarget(world, desired);

		assertEquals(Optional.of(new Position(4.0, 65.0, 2.0)), result);
	}

	@Test
	void safeStandingTargetIsEmptyWhenNothingNearbyIsSafe() {
		Position desired = new Position(4.0, 64.0, 2.0);
		for (int x = 3; x <= 5; x++) {
			for (int z = 1; z <= 3; z++) {
				for (int y = 63; y <= 65; y++) {
					world.hazard(new Position(x, y, z));
				}
			}
		}

		assertTrue(SafetyRules.safeStandingTarget(world, desired).isEmpty());
	}

	/** Simple mutable grid world: everything is safe unless explicitly marked. */
	private static final class GridWorld implements WorldView {
		private final Set<Position> unloaded = new HashSet<>();
		private final Set<Position> blocked = new HashSet<>();
		private final Set<Position> floorless = new HashSet<>();
		private final Set<Position> hazardAt = new HashSet<>();

		void unload(Position position) {
			unloaded.add(position.blockPosition());
		}

		void blocked(Position position) {
			blocked.add(position.blockPosition());
		}

		void noFloor(Position position) {
			floorless.add(position.blockPosition());
		}

		void hazard(Position position) {
			hazardAt.add(position.blockPosition());
		}

		@Override
		public boolean isLoaded(Position position) {
			return !unloaded.contains(position.blockPosition());
		}

		@Override
		public boolean isPassable(Position position) {
			return !blocked.contains(position.blockPosition());
		}

		@Override
		public boolean hasSolidFloor(Position position) {
			return !floorless.contains(position.blockPosition());
		}

		@Override
		public boolean isHazard(Position position) {
			return hazardAt.contains(position.blockPosition());
		}
	}
}
