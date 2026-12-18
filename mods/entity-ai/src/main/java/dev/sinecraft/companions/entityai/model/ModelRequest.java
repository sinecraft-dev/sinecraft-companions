package dev.sinecraft.companions.entityai.model;

import dev.sinecraft.companions.entityai.capability.CapabilityDescriptor;
import java.util.List;
import java.util.Objects;

/** One decision request: current observation, allowed capabilities and recent results. */
public record ModelRequest(String observation, List<CapabilityDescriptor> capabilities, List<String> history) {
	public ModelRequest {
		observation = Objects.requireNonNullElse(observation, "");
		capabilities = List.copyOf(Objects.requireNonNull(capabilities, "capabilities"));
		history = List.copyOf(Objects.requireNonNullElse(history, List.of()));
	}

	public String userPrompt() {
		StringBuilder out = new StringBuilder();
		out.append("Observation:\n").append(observation).append('\n');
		if (!history.isEmpty()) {
			out.append("\nRecent execution results (oldest first):\n");
			for (String line : history) {
				out.append("- ").append(line).append('\n');
			}
		}
		out.append("\nChoose exactly one tool call now.");
		return out.toString();
	}
}
