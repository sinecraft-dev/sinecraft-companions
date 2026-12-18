package dev.sinecraft.companions.entityai.orchestration;

import java.util.List;
import java.util.Objects;

/** Ordered capability steps that realize one goal. Progress is kept so a paused plan can resume in place. */
public final class Plan {
	private final String goalId;
	private final Priority priority;
	private final List<PlanStep> steps;
	private int nextStepIndex;
	private PlanStatus status = PlanStatus.RUNNING;

	public Plan(String goalId, Priority priority, List<PlanStep> steps) {
		if (goalId == null || goalId.isBlank()) {
			throw new IllegalArgumentException("goalId is required");
		}
		this.goalId = goalId;
		this.priority = Objects.requireNonNull(priority, "priority");
		this.steps = List.copyOf(Objects.requireNonNull(steps, "steps"));
		if (this.steps.isEmpty()) {
			throw new IllegalArgumentException("plan needs at least one step");
		}
	}

	public String goalId() {
		return goalId;
	}

	public Priority priority() {
		return priority;
	}

	public List<PlanStep> steps() {
		return steps;
	}

	public int nextStepIndex() {
		return nextStepIndex;
	}

	public PlanStatus status() {
		return status;
	}

	public boolean isFinished() {
		return status != PlanStatus.RUNNING && status != PlanStatus.PAUSED;
	}

	void advance() {
		nextStepIndex++;
	}

	void setStatus(PlanStatus status) {
		this.status = Objects.requireNonNull(status, "status");
	}
}
