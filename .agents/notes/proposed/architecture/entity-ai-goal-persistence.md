# EntityAI goal persistence snapshot

## Context

`EntityMemory` is in-memory only, so long-term goals vanished when the game closed. A design session fixed which values are snapshotted, when the write happens, and which restored goals return. The boundary decision is in [memory storage boundary](entity-ai-memory-storage-boundary.md); the detailed design is in the [design record](../../../../docs/design/entity-ai-goal-plan-memory.md) delivered by task row T-005.

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| One save hook writes a versioned snapshot of retained long-term goals, the active goal id, and confirmed knowledge; restore passes a filter | Bounded save cost, clear restore rules, loader-neutral contract | Mid-term state and plans are rebuilt after a restart |
| Persist every memory tier on each change | Every value survives | A save write per change, stale percepts after reload, a larger snapshot |
| Persist plans and sub-goal progress too | Resume mid-plan | Plans go stale against a changed world |
| Persist nothing | The smallest implementation | Long-term goals are lost when the game closes |

## Decision

The framework writes no save data on a tick. The loader adapter calls one framework save hook at an autosave or world close, and the hook writes a snapshot for each dirty entity that passes the retention rule: `persistence` is `world`, the goal is not expired at the save tick, and the goal is not completed, failed, or cancelled. The snapshot contains those long-term goals, the active goal id, and confirmed knowledge with source and version. It never contains short-term perception, action outcomes, mid-term state unless C-003 selects the cache, plans, sub-goals, sub-goal progress, paused plans, or World Memory paths. A stored goal is restored only when it is not expired, its target resolves, and the recorded knowledge version matches the loaded knowledge base; the decision engine then confirms the restored active goal and the orchestrator builds a new plan. The framework defines a loader-neutral `save(entityId, snapshot)` and `load(entityId)` contract. Binding constraints live in the [project rule](../../../rules/project/sinecraft-companions/rule.md).

## Consequences

- An escape goal or another session goal never returns after a restart.
- Plans and sub-goal progress are rebuilt from the restored goal.
- Removing a vanilla entity drops its runtime memory and removes its snapshot entry at the next checkpoint.
- Mid-term state stays in runtime memory unless C-003 in [CONFIRM.md](../../../../CONFIRM.md) selects the optional cache.

## Validation

The design test plan commits `EntityMemoryTest` to prove the retention rule skips expired, completed, and session goals, `MemorySnapshotTest` (proposed) to prove the restore filter rejects expired goals and missing targets, and a headless dev server run to prove a long-term goal survives `save-all` and a restart while an escape goal does not.
