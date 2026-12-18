package dev.sinecraft.companions.entityai;

import dev.sinecraft.companions.entityai.capability.Capability;
import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import dev.sinecraft.companions.entityai.capability.CapabilityRegistry;
import dev.sinecraft.companions.entityai.capability.CapabilityResult;
import dev.sinecraft.companions.entityai.capability.ParameterSpec;
import dev.sinecraft.companions.entityai.sandbox.CapabilitySandbox;
import dev.sinecraft.companions.entityai.sandbox.ValidationResult;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CapabilitySandboxTest {
	private CapabilitySandbox sandbox;

	@BeforeEach
	void setUp() {
		CapabilityRegistry registry = new CapabilityRegistry();
		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of("move_to", "move",
						ParameterSpec.integer("x", "x", -10, 10),
						ParameterSpec.optionalInteger("z", "z", -10, 10));
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				return CapabilityResult.ok("ok");
			}
		});
		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of("walk", "walk to decimal coordinates",
						ParameterSpec.number("x", "x", -10, 10));
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				return CapabilityResult.ok("ok");
			}
		});
		registry.register(new Capability() {
			@Override
			public CapabilityDescriptor descriptor() {
				return CapabilityDescriptor.of("hidden", "not allowed");
			}

			@Override
			public CapabilityResult execute(Map<String, Object> arguments) {
				return CapabilityResult.ok("ok");
			}
		});
		sandbox = new CapabilitySandbox(registry, Set.of("move_to", "walk"));
	}

	@Test
	void acceptsDecimalNumbersForNumberParameters() {
		ValidationResult result = sandbox.validate("walk", Map.of("x", 3.25));
		assertTrue(result.accepted());
		assertEquals(3.25, result.arguments().get("x"));
	}

	@Test
	void acceptsValidArgumentsAndNormalizesIntegers() {
		ValidationResult result = sandbox.validate("move_to", Map.of("x", 3.0, "z", 4L));
		assertTrue(result.accepted());
		assertEquals(3L, result.arguments().get("x"));
		assertEquals(4L, result.arguments().get("z"));
	}

	@Test
	void rejectsCapabilityOutsideAllowList() {
		ValidationResult result = sandbox.validate("hidden", Map.of());
		assertFalse(result.accepted());
		assertTrue(result.reason().contains("not allowed"));
	}

	@Test
	void rejectsUnknownCapability() {
		ValidationResult result = sandbox.validate("missing", Map.of());
		assertFalse(result.accepted());
		assertTrue(result.reason().contains("not allowed"));
	}

	@Test
	void rejectsMissingUnknownAndInvalidArguments() {
		assertFalse(sandbox.validate("move_to", Map.of()).accepted());
		assertFalse(sandbox.validate("move_to", Map.of("x", 1, "extra", 2)).accepted());
		assertFalse(sandbox.validate("move_to", Map.of("x", "1")).accepted());
		assertFalse(sandbox.validate("move_to", Map.of("x", 1.5)).accepted());
		assertFalse(sandbox.validate("move_to", Map.of("x", 100)).accepted());
	}
}
