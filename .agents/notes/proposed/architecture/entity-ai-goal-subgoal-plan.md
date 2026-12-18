# EntityAI active goal and sub-goal plan

## Context

The framework had an active goal id and a flat plan, and the relation between one goal, its plan, and nested sub-goals was undefined. A design session fixed the ownership and lifetime of each part. The decision record is part of the [detailed design](../../../../docs/design/entity-ai-goal-plan-memory.md) delivered by task row T-005.

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| One active goal with one plan; a sub-goal is a plan step with its own plan and is not long-term memory | One active context; sub-goals are rebuilt instead of stored; results aggregate to the parent | The orchestrator has to aggregate sub-goal results and rebuild plans after a restart |
| Each sub-goal is a long-term goal in `EntityMemory` | A sub-goal survives a restart | Memory and save growth, and competing priorities for parts of one task |
| A plan holds only flat capability calls | The simplest model | Multi-step goals cannot reuse sub-goals or aggregate results |

## Decision

An entity has one active goal at a time and one plan that executes it; candidate goals that are not active stay in memory for the decision engine to select. A plan step is either a capability call or a sub-goal, and a sub-goal belongs to the plan of its parent goal with its own plan. A sub-goal is not stored as a long-term goal in `EntityMemory` and never enters the world save; the orchestrator creates, maintains, and adjusts sub-goals and combines their results to decide whether the parent goal is reached. The goal lifecycle in the [detailed design](../../../../docs/design/entity-ai-goal-plan-memory.md) defines completion, vanish, infeasibility, and pause. Binding constraints live in the [project rule](../../../rules/project/sinecraft-companions/rule.md).

## Consequences

- Plans, sub-goals, and sub-goal progress are rebuilt from the restored goal after a restart.
- A paused lower plan resumes at its saved step after a higher-level goal preempts it.
- The end of a goal ends its plan and never stops the main loop of the entity.

## Validation

The design test plan commits `OrchestratorTest` to prove that sub-goal results aggregate to the parent goal, and `FrameworkIntegrationTest` to prove that decision, memory, and orchestration agree on one goal life cycle.
