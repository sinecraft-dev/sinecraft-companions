# EntityAI memory promotion

## Context

Perception, mid-term state, long-term goals, and structured knowledge coexist in `EntityMemory`, and several components could write it. A design session fixed how an observation is promoted and which component performs the write. The decision record is part of the [detailed design](../../../../docs/design/entity-ai-goal-plan-memory.md) delivered by task row T-005.

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| The decision engine screens and the orchestrator confirms before the memory system writes; knowledge needs repeated validation and owner confirmation | One write path; behaviour cannot corrupt memory | A write waits for confirmation and keeps source and version metadata |
| Any subsystem writes `EntityMemory` directly | Fewer steps | Behaviour and orchestration can mutate memory without a promotion policy |
| Keep everything as short-term perception with no promotion | The smallest policy | No long-term goals and no confirmed knowledge |

## Decision

Short-term perception stays in runtime memory. A percept becomes mid-term state or a long-term goal only after the decision engine screens it and the orchestrator confirms the related outcome, and the memory system performs the write. A tool result is verified by the decision engine and handed to the memory system. An entry becomes structured knowledge only after repeated validation and owner confirmation, keeping its source and version. Behaviour and orchestration never write memory directly. Binding constraints live in the [project rule](../../../rules/project/sinecraft-companions/rule.md).

## Consequences

- Every memory write has one caller, the memory system, and one promotion policy.
- Confirmed knowledge carries provenance and is replaced when the knowledge version changes.
- Short-term perception and action outcomes are never written to the world save.

## Validation

The design test plan tracks the memory retention rule in `EntityMemoryTest`, and `FrameworkIntegrationTest` proves that decision, memory, and orchestration agree on the goal life cycle that drives promotion.
