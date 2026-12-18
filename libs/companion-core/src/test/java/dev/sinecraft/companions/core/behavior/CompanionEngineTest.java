package dev.sinecraft.companions.core.behavior;

import dev.sinecraft.companions.core.Companion;
import dev.sinecraft.companions.core.CompanionKey;
import dev.sinecraft.companions.core.CompanionRuntime;
import dev.sinecraft.companions.core.TestSupport;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompanionEngineTest {
	private static final CompanionKey FOLLOW = CompanionKey.parse("companion_follow:follow");
	private static final CompanionKey ASSIST = CompanionKey.parse("companion_team_assist:assist");
	private static final UUID COMPANION_ID = new UUID(0, 1);
	private static final Companion COMPANION = TestSupport.companion(COMPANION_ID);

	private final CompanionRuntime runtime = new CompanionRuntime();
	private final List<String> log = new ArrayList<>();

	@Test
	void dispatchesAcquireTickAndReleaseCallbacksInOrder() {
		RecordingBehavior follow = new RecordingBehavior(FOLLOW, 1, log);
		runtime.behaviors().register(follow);

		runtime.tick(context(0L));
		runtime.tick(context(1L));
		follow.wantsControl = false;
		runtime.tick(context(2L));

		assertEquals(List.of("follow:acquire", "follow:tick", "follow:tick", "follow:release:COMPLETED"), log);
	}

	@Test
	void dispatchPreemptionOrderAndMissedTickWhenNoBehaviorActive() {
		RecordingBehavior follow = new RecordingBehavior(FOLLOW, 1, log);
		RecordingBehavior assist = new RecordingBehavior(ASSIST, 5, log).idle();
		runtime.behaviors().register(follow);
		runtime.behaviors().register(assist);

		runtime.tick(context(0L));
		assist.wantsControl = true;
		runtime.tick(context(1L));
		assist.wantsControl = false;
		follow.wantsControl = false;
		runtime.tick(context(2L));
		runtime.tick(context(3L));

		assertEquals(List.of(
				"follow:acquire", "follow:tick",
				"follow:release:PREEMPTED", "assist:acquire", "assist:tick",
				"assist:release:COMPLETED"), log);
	}

	@Test
	void behaviorChangedEventFiresOnlyOnTransitions() {
		RecordingBehavior follow = new RecordingBehavior(FOLLOW, 1, log);
		runtime.behaviors().register(follow);
		List<BehaviorDecision> decisions = new ArrayList<>();
		runtime.events().onBehaviorChanged((companion, decision) -> decisions.add(decision));

		runtime.tick(context(0L));
		runtime.tick(context(1L));
		runtime.tick(context(2L));
		follow.wantsControl = false;
		runtime.tick(context(3L));

		assertEquals(List.of(Transition.ACQUIRED, Transition.RELEASED), decisions.stream().map(BehaviorDecision::transition).toList());
		assertEquals(Optional.of(FOLLOW), decisions.get(0).activeId());
		assertEquals(Optional.of(FOLLOW), decisions.get(1).previousBehavior().map(CompanionBehavior::id));
	}

	@Test
	void removeNotifiesListenersAndClearsArbiterState() {
		RecordingBehavior follow = new RecordingBehavior(FOLLOW, 1, log);
		runtime.behaviors().register(follow);
		List<UUID> removed = new ArrayList<>();
		runtime.events().onCompanionRemoved(removed::add);

		runtime.tick(context(0L));
		runtime.engine().remove(COMPANION_ID);

		assertEquals(List.of(COMPANION_ID), removed);
		assertEquals(Optional.empty(), runtime.arbiter().activeBehavior(COMPANION_ID));
	}

	@Test
	void duplicateBehaviorRegistrationIsRejected() {
		runtime.behaviors().register(new RecordingBehavior(FOLLOW, 1, log));
		assertThrows(IllegalStateException.class, () -> runtime.behaviors().register(new RecordingBehavior(FOLLOW, 2, log)));
	}

	@Test
	void registrationOrderIsPreserved() {
		RecordingBehavior follow = new RecordingBehavior(FOLLOW, 1, log);
		RecordingBehavior assist = new RecordingBehavior(ASSIST, 1, log);
		runtime.behaviors().register(follow);
		runtime.behaviors().register(assist);

		assertEquals(List.of(follow, assist), runtime.behaviors().all());
		assertEquals(Optional.of(assist), runtime.behaviors().find(ASSIST));
		assertEquals(2, runtime.behaviors().size());
	}

	private static BehaviorContext context(long gameTime) {
		return new BehaviorContext(COMPANION, TestSupport.OpenWorld.INSTANCE, Optional.empty(), gameTime);
	}

	private static final class RecordingBehavior implements CompanionBehavior {
		private final CompanionKey id;
		private final int priority;
		private final List<String> log;
		boolean wantsControl = true;

		private RecordingBehavior(CompanionKey id, int priority, List<String> log) {
			this.id = id;
			this.priority = priority;
			this.log = log;
		}

		RecordingBehavior idle() {
			this.wantsControl = false;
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
		public void onAcquire(BehaviorContext context) {
			log.add(id.path() + ":acquire");
		}

		@Override
		public void onTick(BehaviorContext context) {
			log.add(id.path() + ":tick");
		}

		@Override
		public void onRelease(BehaviorContext context, ReleaseReason reason) {
			log.add(id.path() + ":release:" + reason.name());
		}
	}
}
