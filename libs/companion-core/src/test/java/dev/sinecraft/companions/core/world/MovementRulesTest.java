package dev.sinecraft.companions.core.world;

import dev.sinecraft.companions.core.Position;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovementRulesTest {
	private static final Position ORIGIN = new Position(0.0, 64.0, 0.0);

	@Test
	void clampStepLeavesShortMovesUntouched() {
		Position target = new Position(3.0, 64.0, 4.0);
		assertEquals(target, MovementRules.clampStep(ORIGIN, target, 10.0));
		assertEquals(ORIGIN, MovementRules.clampStep(ORIGIN, ORIGIN, 10.0));
	}

	@Test
	void clampStepScalesLongMovesToMaxDistance() {
		Position clamped = MovementRules.clampStep(ORIGIN, new Position(6.0, 64.0, 8.0), 5.0);

		assertEquals(3.0, clamped.x(), 1e-9);
		assertEquals(64.0, clamped.y(), 1e-9);
		assertEquals(4.0, clamped.z(), 1e-9);
		assertEquals(5.0, clamped.distanceTo(ORIGIN), 1e-9);
	}

	@Test
	void clampStepWithNonPositiveDistanceStaysPut() {
		assertEquals(ORIGIN, MovementRules.clampStep(ORIGIN, new Position(10.0, 64.0, 0.0), 0.0));
	}

	@Test
	void stepTowardStopsInsideStopDistance() {
		Position target = new Position(10.0, 64.0, 0.0);

		assertEquals(Optional.empty(), MovementRules.stepToward(new Position(9.0, 64.0, 0.0), target, 1.0, 2.0));
		assertEquals(Optional.empty(), MovementRules.stepToward(ORIGIN, target, 0.0, 2.0));
	}

	@Test
	void stepTowardMovesAtSpeedButNotIntoStopDistance() {
		Position target = new Position(10.0, 64.0, 0.0);

		Optional<Position> moved = MovementRules.stepToward(ORIGIN, target, 3.0, 2.0);
		assertEquals(Optional.of(new Position(3.0, 64.0, 0.0)), moved);

		Optional<Position> lastStep = MovementRules.stepToward(new Position(7.5, 64.0, 0.0), target, 3.0, 2.0);
		assertEquals(Optional.of(new Position(8.0, 64.0, 0.0)), lastStep);
	}

	@Test
	void leashRuleClassifiesDistances() {
		LeashRule rule = new LeashRule(16.0, 32.0);
		Position owner = ORIGIN;

		assertEquals(LeashStatus.WITHIN, rule.evaluate(new Position(16.0, 64.0, 0.0), owner));
		assertEquals(LeashStatus.RECALL, rule.evaluate(new Position(20.0, 64.0, 0.0), owner));
		assertEquals(LeashStatus.LOST, rule.evaluate(new Position(32.0, 64.0, 0.0), owner));
		assertEquals(LeashStatus.WITHIN, rule.evaluate(owner, owner));
	}

	@Test
	void leashRuleValidatesThresholds() {
		assertThrows(IllegalArgumentException.class, () -> new LeashRule(0.0, 10.0));
		assertThrows(IllegalArgumentException.class, () -> new LeashRule(20.0, 10.0));
		assertThrows(IllegalArgumentException.class, () -> new LeashRule(Double.NaN, 10.0));
	}

	@Test
	void leashRuleAllowsZeroTeleportDistance() {
		LeashRule rule = new LeashRule(5.0, 5.0);
		assertTrue(rule.evaluate(new Position(5.0, 64.0, 0.0), ORIGIN) == LeashStatus.LOST);
	}
}
