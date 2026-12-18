package dev.sinecraft.companions.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanionTypesTest {
	private static final CompanionKey HEART = CompanionKey.parse("companion_core:heart");

	@Test
	void parsesAndFormatsKeys() {
		CompanionKey key = CompanionKey.parse("companion_follow:trail/follow");
		assertEquals("companion_follow", key.namespace());
		assertEquals("trail/follow", key.path());
		assertEquals("companion_follow:trail/follow", key.toString());
	}

	@Test
	void rejectsMalformedKeys() {
		assertThrows(IllegalArgumentException.class, () -> CompanionKey.parse("no_namespace"));
		assertThrows(IllegalArgumentException.class, () -> CompanionKey.parse(":missing_namespace"));
		assertThrows(IllegalArgumentException.class, () -> CompanionKey.parse("companion_follow:"));
		assertThrows(IllegalArgumentException.class, () -> CompanionKey.of("Upper Case", "follow"));
		assertThrows(IllegalArgumentException.class, () -> CompanionKey.of("companion_follow", "Upper"));
	}

	@Test
	void companionTypeCarriesImmutableTraits() {
		CompanionKey followTrait = CompanionKey.parse("companion_follow:can_follow");
		CompanionType base = CompanionType.of(HEART);
		CompanionType tagged = base.withTrait(followTrait);

		assertTrue(base.traits().isEmpty());
		assertTrue(tagged.hasTrait(followTrait));
		assertFalse(base.hasTrait(followTrait));
		assertEquals(tagged, tagged.withTrait(followTrait));
		assertThrows(UnsupportedOperationException.class, () -> tagged.traits().add(HEART));
	}

	@Test
	void registryRegistersAndLooksUpTypes() {
		CompanionRegistry registry = new CompanionRegistry();
		List<CompanionType> notified = new ArrayList<>();
		registry.onRegister(notified::add);

		CompanionType type = registry.register(CompanionType.of(HEART));

		assertTrue(registry.contains(HEART));
		assertEquals(type, registry.require(HEART));
		assertTrue(registry.find(HEART).isPresent());
		assertFalse(registry.find(CompanionKey.parse("companion_core:missing")).isPresent());
		assertEquals(List.of(type), notified);
		assertEquals(1, registry.size());
		assertThrows(IllegalArgumentException.class, () -> registry.require(CompanionKey.parse("companion_core:missing")));
	}

	@Test
	void registryRejectsDuplicateTypes() {
		CompanionRegistry registry = new CompanionRegistry();
		registry.register(CompanionType.of(HEART));
		assertThrows(IllegalStateException.class, () -> registry.register(CompanionType.of(HEART)));
	}

	@Test
	void servicesAreTypeCheckedAndUnique() {
		CompanionServices services = new CompanionServices();
		assertFalse(services.contains(HEART));
		assertTrue(services.find(HEART, String.class).isEmpty());

		services.register(HEART, "value");

		assertTrue(services.contains(HEART));
		assertEquals("value", services.require(HEART, String.class));
		assertTrue(services.find(HEART, Integer.class).isEmpty());
		assertThrows(IllegalStateException.class, () -> services.register(HEART, "other"));
	}

	@Test
	void positionDistanceHelpers() {
		Position a = new Position(0.0, 64.0, 0.0);
		Position b = new Position(3.0, 68.0, 4.0);

		assertEquals(5.0, a.horizontalDistanceTo(b), 1e-9);
		assertEquals(Math.sqrt(41.0), a.distanceTo(b), 1e-9);
		assertEquals(new Position(0.0, 65.0, 0.0), a.above());
		assertEquals(new Position(0.0, 63.0, 0.0), a.below());
		assertEquals(new Position(1.0, 64.0, 2.0), a.offset(1.0, 0.0, 2.0));
		assertEquals(new Position(2.0, 64.0, 3.0), new Position(2.7, 64.2, 3.9).blockPosition());
	}

	@Test
	void companionDefaults() {
		Companion companion = new Companion() {
			@Override
			public UUID id() {
				return new UUID(0, 1);
			}

			@Override
			public CompanionKey typeId() {
				return HEART;
			}

			@Override
			public Position position() {
				return Position.ORIGIN;
			}
		};
		assertTrue(companion.ownerPosition().isEmpty());
		assertTrue(companion.isAlive());
	}
}
