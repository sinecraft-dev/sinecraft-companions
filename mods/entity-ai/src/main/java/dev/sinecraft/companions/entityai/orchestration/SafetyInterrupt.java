package dev.sinecraft.companions.entityai.orchestration;

import java.util.Objects;

/** Reason a safety policy stopped a plan before its next step. */
public record SafetyInterrupt(SafetyEvent event, String detail) {
	public SafetyInterrupt {
		Objects.requireNonNull(event, "event");
		detail = detail == null ? "" : detail;
	}
}
