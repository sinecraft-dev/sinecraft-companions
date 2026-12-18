# EntityAI goal priority ownership

## Context

The EntityAI orchestrator accepted a priority argument when it submitted a plan, so a plan carried a second copy of the level that the goal owned. A design session fixed where priority lives and how preemption reads it. The decision record is part of the [detailed design](../../../../docs/design/entity-ai-goal-plan-memory.md) delivered by task row T-005.

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| Priority is an attribute of the goal, and the plan reads it from the goal | One owner for the level; a level change applies to the running plan without a second copy | Every preemption check reads the goal instead of a local field |
| The plan keeps its own priority copy supplied at submit time | A local field with no lookup | Two copies can drift, and a level change has to sync the plan |
| Priority is set on each capability step | Per-step control | Fragments goal-level preemption and breaks the priority arbiter contract |

## Decision

A goal owns its priority and a plan keeps no copy; the plan reads the priority of its goal at every preemption check. `PriorityArbiter.canPreempt` keeps its matrix: NORMAL is preempted by LOCKED and EMERGENCY, LOCKED only by EMERGENCY, and EMERGENCY by nothing. `Orchestrator.submit` drops its priority argument as described in the [detailed design](../../../../docs/design/entity-ai-goal-plan-memory.md). Binding constraints live in the [project rule](../../../rules/project/sinecraft-companions/rule.md).

## Consequences

- A level change on the active goal applies to its running plan without an extra write.
- The orchestrator interface changes from a priority argument to a goal lookup.
- The triggers that produce LOCKED and low-health EMERGENCY stay open in C-001 and C-002 of [CONFIRM.md](../../../../CONFIRM.md).

## Validation

The design test plan commits `OrchestratorTest` to prove that a plan reads the priority of its goal and that a level change applies to a running plan.
