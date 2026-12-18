package dev.sinecraft.companions.core.behavior;

import dev.sinecraft.companions.core.Companion;
import dev.sinecraft.companions.core.CompanionKey;
import dev.sinecraft.companions.core.TestSupport;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BehaviorArbiterTest {
	private static final CompanionKey FOLLOW = CompanionKey.parse("companion_follow:follow");
	private static final CompanionKey PATROL = CompanionKey.parse("companion_patrol:patrol");
	private static final CompanionKey ASSIST = CompanionKey.parse("companion_team_assist:assist");
	private static final UUID COMPANION_ID = new UUID(0, 1);

	private final BehaviorArbiter arbiter = new BehaviorArbiter();
	private final BehaviorContext context = context(0L);

	@Test
	void noRequestYieldsNone() {
		BehaviorDecision decision = arbiter.tick(context, List.of(stub(FOLLOW, 1).wants(false)));

		assertEquals(Transition.NONE, decision.transition());
		assertFalse(decision.hasActiveBehavior());
		assertTrue(decision.previousBehavior().isEmpty());
		assertTrue(decision.releaseReason().isEmpty());
	}

	@Test
	void highestPriorityRequesterAcquires() {
		StubBehavior follow = stub(FOLLOW, 1);
		StubBehavior assist = stub(ASSIST, 5);
		StubBehavior patrol = stub(PATROL, 3);

		BehaviorDecision decision = arbiter.tick(context, List.of(follow, patrol, assist));

		assertEquals(Transition.ACQUIRED, decision.transition());
		assertEquals(Optional.of(assist), decision.activeBehavior());
		assertEquals(Optional.of(ASSIST), decision.activeId());
		assertTrue(decision.previousBehavior().isEmpty());
		assertEquals(Optional.of(ASSIST), arbiter.activeBehavior(COMPANION_ID));
	}

	@Test
	void equalPriorityTieKeepsRegistrationOrderOnAcquire() {
		CompanionBehavior first = stub(FOLLOW, 2);
		CompanionBehavior second = stub(PATROL, 2);

		BehaviorDecision decision = arbiter.tick(context, List.of(first, second));

		assertEquals(Transition.ACQUIRED, decision.transition());
		assertEquals(Optional.of(first), decision.activeBehavior());
	}

	@Test
	void activeBehaviorKeepsControlOnEqualPriorityTie() {
		StubBehavior follow = stub(FOLLOW, 2);
		StubBehavior patrol = stub(PATROL, 2);

		arbiter.tick(context, List.of(follow, patrol));
		BehaviorDecision decision = arbiter.tick(context(1L), List.of(follow, patrol));

		assertEquals(Transition.KEPT, decision.transition());
		assertEquals(Optional.of(follow), decision.activeBehavior());
		assertTrue(decision.previousBehavior().isEmpty());
		assertTrue(decision.releaseReason().isEmpty());
	}

	@Test
	void higherPriorityPreemptsActiveBehavior() {
		StubBehavior follow = stub(FOLLOW, 1);
		StubBehavior assist = stub(ASSIST, 5).wants(false);

		arbiter.tick(context(0L), List.of(follow, assist));
		assist.wants(true);
		BehaviorDecision decision = arbiter.tick(context(1L), List.of(follow, assist));

		assertEquals(Transition.SWITCHED, decision.transition());
		assertEquals(Optional.of(assist), decision.activeBehavior());
		assertEquals(Optional.of(follow), decision.previousBehavior());
		assertEquals(Optional.of(ReleaseReason.PREEMPTED), decision.releaseReason());
	}

	@Test
	void minHoldTicksDelaysPreemption() {
		StubBehavior follow = stub(FOLLOW, 1).minHold(3);
		StubBehavior assist = stub(ASSIST, 5).wants(false);

		arbiter.tick(context(10L), List.of(follow, assist));
		assist.wants(true);

		BehaviorDecision stillHeld = arbiter.tick(context(12L), List.of(follow, assist));
		assertEquals(Transition.KEPT, stillHeld.transition());
		assertEquals(Optional.of(follow), stillHeld.activeBehavior());

		BehaviorDecision preempted = arbiter.tick(context(13L), List.of(follow, assist));
		assertEquals(Transition.SWITCHED, preempted.transition());
		assertEquals(Optional.of(assist), preempted.activeBehavior());
		assertEquals(Optional.of(ReleaseReason.PREEMPTED), preempted.releaseReason());
	}

	@Test
	void releasingActiveBehaviorWithoutReplacement() {
		StubBehavior follow = stub(FOLLOW, 1);

		arbiter.tick(context(0L), List.of(follow));
		follow.wants(false);
		BehaviorDecision decision = arbiter.tick(context(1L), List.of(follow));

		assertEquals(Transition.RELEASED, decision.transition());
		assertFalse(decision.hasActiveBehavior());
		assertEquals(Optional.of(follow), decision.previousBehavior());
		assertEquals(Optional.of(ReleaseReason.COMPLETED), decision.releaseReason());
		assertTrue(arbiter.activeBehavior(COMPANION_ID).isEmpty());
	}

	@Test
	void anotherBehaviorCanTakeOverOnTheTickTheActiveOneStops() {
		StubBehavior follow = stub(FOLLOW, 5);
		StubBehavior patrol = stub(PATROL, 1).wants(false);

		arbiter.tick(context(0L), List.of(follow, patrol));
		follow.wants(false);
		patrol.wants(true);
		BehaviorDecision decision = arbiter.tick(context(1L), List.of(follow, patrol));

		assertEquals(Transition.SWITCHED, decision.transition());
		assertEquals(Optional.of(patrol), decision.activeBehavior());
		assertEquals(Optional.of(follow), decision.previousBehavior());
		assertEquals(Optional.of(ReleaseReason.COMPLETED), decision.releaseReason());
	}

	@Test
	void cooldownBlocksReacquiringAfterRelease() {
		StubBehavior follow = stub(FOLLOW, 1).cooldown(5);

		arbiter.tick(context(0L), List.of(follow));
		follow.wants(false);
		arbiter.tick(context(1L), List.of(follow));
		follow.wants(true);

		BehaviorDecision blocked = arbiter.tick(context(3L), List.of(follow));
		assertEquals(Transition.NONE, blocked.transition());

		BehaviorDecision allowed = arbiter.tick(context(6L), List.of(follow));
		assertEquals(Transition.ACQUIRED, allowed.transition());
		assertEquals(Optional.of(follow), allowed.activeBehavior());
	}

	@Test
	void cooldownOfReleasedBehaviorLetsAnotherBehaviorTakeOver() {
		StubBehavior follow = stub(FOLLOW, 5).cooldown(10);
		StubBehavior patrol = stub(PATROL, 1).wants(false);

		arbiter.tick(context(0L), List.of(follow, patrol));
		follow.wants(false);
		patrol.wants(true);
		BehaviorDecision decision = arbiter.tick(context(1L), List.of(follow, patrol));

		assertEquals(Transition.SWITCHED, decision.transition());
		assertEquals(Optional.of(patrol), decision.activeBehavior());

		follow.wants(true);
		BehaviorDecision stillPatrol = arbiter.tick(context(2L), List.of(follow, patrol));
		assertEquals(Transition.KEPT, stillPatrol.transition());
		assertEquals(Optional.of(patrol), stillPatrol.activeBehavior());
	}

	@Test
	void stateIsTrackedPerCompanion() {
		UUID firstId = new UUID(0, 1);
		UUID secondId = new UUID(0, 2);
		StubBehavior follow = stub(FOLLOW, 1);
		StubBehavior assist = stub(ASSIST, 5);

		Companion first = TestSupport.companion(firstId);
		Companion second = TestSupport.companion(secondId);

		arbiter.tick(contextFor(first, 0L), List.of(follow, assist));
		BehaviorDecision secondDecision = arbiter.tick(contextFor(second, 0L), List.of(follow, assist));

		assertEquals(Optional.of(assist), secondDecision.activeBehavior());
		assertEquals(Optional.of(ASSIST), arbiter.activeBehavior(firstId));
		assertEquals(Optional.of(ASSIST), arbiter.activeBehavior(secondId));

		arbiter.remove(firstId);
		assertTrue(arbiter.activeBehavior(firstId).isEmpty());
		assertTrue(arbiter.activeBehavior(secondId).isPresent());
	}

	@Test
	void removingSessionLetsBehaviorAcquireFresh() {
		StubBehavior follow = stub(FOLLOW, 1);

		arbiter.tick(context(0L), List.of(follow));
		arbiter.remove(COMPANION_ID);

		BehaviorDecision decision = arbiter.tick(context(1L), List.of(follow));
		assertEquals(Transition.ACQUIRED, decision.transition());
	}

	@Test
	void unregisteredActiveBehaviorIsDropped() {
		StubBehavior follow = stub(FOLLOW, 1);

		arbiter.tick(context(0L), List.of(follow));
		BehaviorDecision decision = arbiter.tick(context(1L), List.of());

		assertEquals(Transition.NONE, decision.transition());
		assertTrue(arbiter.activeBehavior(COMPANION_ID).isEmpty());
	}

	private static BehaviorContext context(long gameTime) {
		return contextFor(TestSupport.companion(COMPANION_ID), gameTime);
	}

	private static BehaviorContext contextFor(Companion companion, long gameTime) {
		return new BehaviorContext(companion, TestSupport.OpenWorld.INSTANCE, Optional.empty(), gameTime);
	}

	private static StubBehavior stub(CompanionKey id, int priority) {
		return new StubBehavior(id, priority);
	}

	private static final class StubBehavior implements CompanionBehavior {
		private final CompanionKey id;
		private final int priority;
		private boolean wantsControl = true;
		private int cooldownTicks;
		private int minHoldTicks;

		private StubBehavior(CompanionKey id, int priority) {
			this.id = id;
			this.priority = priority;
		}

		StubBehavior wants(boolean wantsControl) {
			this.wantsControl = wantsControl;
			return this;
		}

		StubBehavior cooldown(int cooldownTicks) {
			this.cooldownTicks = cooldownTicks;
			return this;
		}

		StubBehavior minHold(int minHoldTicks) {
			this.minHoldTicks = minHoldTicks;
			return this;
		}

		@Override
		public CompanionKey id() {
			return id;
		}

		@Override
		public Optional<BehaviorRequest> request(BehaviorContext context) {
			return wantsControl ? Optional.of(BehaviorRequest.of(priority)) : Optional.empty();
		}

		@Override
		public int minHoldTicks() {
			return minHoldTicks;
		}

		@Override
		public int cooldownTicks() {
			return cooldownTicks;
		}
	}
}
