# EntityAI memory storage boundary

## Context

The EntityAI framework keeps goals and state in `EntityMemory`, an in-memory store with no persistence. The owner asked where each kind of memory lives, how a goal survives a game restart, and which data the world save may contain. The question came with task row T-005 and the [design record](../../../../docs/design/entity-ai-goal-plan-memory.md).

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| Runtime memory as the main path, with a world-save snapshot of retained long-term goals and confirmed knowledge only | Goals continue after a restart; no save write on a tick; short-term perception and mid-term state cost nothing to persist | Mid-term state is rebuilt from vanilla entity data after a restart, unless C-003 selects the optional cache |
| Persist every memory tier to the world save on each change | Every value survives a restart | A save write per change, stale percepts after a reload, and a larger snapshot |
| Keep everything in runtime memory and persist nothing | The smallest implementation | Long-term goals are lost when the game closes |

## Decision

Runtime memory will be the main path for all memory. The framework will write a snapshot only at a world save checkpoint, and the snapshot will contain long-term goals that pass the retention rule and confirmed structured knowledge. Short-term perception will never be written to the world save. Mid-term state will stay in runtime memory by default; the optional cache is decided by C-003. Binding constraints live in the [project rule](../../../rules/project/sinecraft-companions/rule.md).

## Consequences

- A goal continues across sessions only when it is a long-term goal that is not expired, completed, failed, or cancelled at the save tick.
- Plans, sub-goals, and sub-goal progress are not stored. The orchestrator rebuilds a plan from the restored goal.
- Session goals such as the escape goal never return after a restart.
- Position data of the replay mod is not part of this boundary: EntityAI reads it and writes nothing.

## Validation

The unit tests listed in the design record prove the retention rule and the restore filter. A manual run on a headless dev server proves that a long-term goal continues after `save-all` and a restart, and that an escape goal does not return.
