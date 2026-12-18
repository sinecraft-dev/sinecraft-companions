package dev.sinecraft.companions.core;

import dev.sinecraft.companions.core.world.WorldView;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Shared test doubles for the pure-Java core tests. */
public final class TestSupport {
	private TestSupport() {
	}

	public static Companion companion(UUID id) {
		return companion(id, Position.ORIGIN, Optional.empty());
	}

	public static Companion companion(UUID id, Position position, Optional<Position> ownerPosition) {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(position, "position");
		CompanionKey typeId = CompanionKey.parse("companion_core:test_companion");
		return new Companion() {
			@Override
			public UUID id() {
				return id;
			}

			@Override
			public CompanionKey typeId() {
				return typeId;
			}

			@Override
			public Position position() {
				return position;
			}

			@Override
			public Optional<Position> ownerPosition() {
				return ownerPosition;
			}
		};
	}

	/** A world where every position is loaded, passable, supported and harmless. */
	public static final class OpenWorld implements WorldView {
		public static final OpenWorld INSTANCE = new OpenWorld();

		@Override
		public boolean isLoaded(Position position) {
			return true;
		}

		@Override
		public boolean isPassable(Position position) {
			return true;
		}

		@Override
		public boolean hasSolidFloor(Position position) {
			return true;
		}

		@Override
		public boolean isHazard(Position position) {
			return false;
		}
	}
}
