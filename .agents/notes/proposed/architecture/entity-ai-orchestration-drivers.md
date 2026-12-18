# EntityAI orchestration drivers

## Context

The orchestrator executes plans step by step, and plans come today from a model that chooses among allowed capabilities. The owner asked that the orchestrator also be drivable by code or a script, because a model call costs more at runtime. The question came with task row T-005 and the [design record](../../../../docs/design/entity-ai-goal-plan-memory.md).

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| One driver seam with a model driver now and a code or script driver later, behind the same Goal, Plan, preemption, and completion rules | The current phase stays simple to implement, and a later switch lowers the runtime overhead without changing behaviour semantics | One interface to define and to keep identical for both drivers |
| A model driver only | The smallest interface | Every plan costs a model call, and the lower-cost path stays closed |
| A code or script driver only | No model call | The first implementation is larger, and the model path is closed |

## Decision

The orchestrator will have one driver seam. The current phase will use the model driver. A code or script driver will be added later. Both drivers will pass through the same priority preemption, completion detection, sandbox validation, and safety policy. Binding constraints live in the [project rule](../../../rules/project/sinecraft-companions/rule.md).

## Consequences

- A driver produces, maintains, and adjusts a plan. It does not own the goal, and a plan reads the priority of its goal.
- The language and format of the scripts stay open and enter the task board as their own row.
- The trigger conditions for the EMERGENCY and LOCKED levels stay open in C-001 and C-002.

## Validation

The unit tests listed in the design record prove that a plan reads the priority of its goal and that sub-goal results aggregate to the parent goal. A driver switch in the integration test produces the same plan outcome for the same goal.
