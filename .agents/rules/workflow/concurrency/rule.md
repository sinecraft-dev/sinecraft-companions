# rule

Knowledge base: [reference.md](../../../references/workflow/concurrency/reference.md)

## Scope

One queued task usually contains several independent pieces. This rule decides which pieces run in parallel and how results merge.

## When to split

Split only when all three hold:

1. The request yields two or more units, each carrying one outcome.
2. The units touch disjoint paths; a shared file, export, or schema is a contract, not a unit.
3. The batch touches at least three files or two layers, so the setup cost stays below the serial cost.

Below the threshold, run serial and write `serial` in the row's group with one reason. Parallelism is a measured choice, not a default: a two-file fix split across three agents costs more than doing it twice.

## Must
- Split a task into units before starting, and mark each unit with a concurrency group in the task queue row.
- Run units of the same group in parallel when they touch disjoint files, share no runtime state, and their checks do not interfere.
- Keep units serial when they edit the same file, depend on each other's output, or change one shared contract such as a database schema or a shared export.
- Validate once per batch after all parallel units finish: build, self-test, and the gates relevant to the touched layers.
- Merge a partially failed batch: land the successful units, then write the failed ones back to the queue with the failure reason instead of blocking the whole batch.
- Record in the commit message which queue ids the batch closes.

## Delegation

- An independent unit is delegated to its own sub-agent, and all units of a group start in the same turn; the main session splits, integrates, and validates instead of doing every unit itself.
- Each sub-agent gets one bounded objective and the paths it owns, and it must not edit outside them.
- Contracts stay with the main session: shared exports, database schema, generated artifacts, and the queue file itself.
- A sub-agent that returns nothing usable is not relaunched for the same objective; the main session takes that unit over and records why.
- The batch validation states which unit went to which agent and what came back.

## Must not

- Parallelise a unit that another unit's validation depends on.
- Run two agents against the same working tree region; overlap means serial or an isolated worktree under the [branch rule](../branch/rule.md).
- Claim concurrency without a disjoint-path check; the split is evidence, not intent.
- Keep an independent unit in the main session while a sub-agent could run it in the same turn; that is serial work wearing a parallel plan.

## Done criteria

- Each queue row lists its concurrency group or states why it is serial
- A batch ends with one validation pass covering every unit it merged

Skill entry point: [skills\workflow-concurrency\SKILL.md](../../../skills/workflow-concurrency/SKILL.md). Category index: [rule.md](../rule.md).
