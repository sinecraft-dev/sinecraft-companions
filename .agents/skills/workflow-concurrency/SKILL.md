---
name: workflow-concurrency
description: Split a queued task into parallel units with disjoint paths and validate the batch once. Use when a task has independent parts or sub-agents are available.
---

# skill

## When to use

A queued row covers several independent pieces and clears the threshold in [the concurrency rule](../../rules/workflow/concurrency/rule.md): two or more units, disjoint paths, and at least three files or two layers. Below the threshold the work stays serial, with one reason on the row.

## Inputs

- The queued row and its affected paths
- The shared contracts the units depend on

## Steps

1. List the units and the paths each one owns.
2. Check disjointness: a path in two units means one group, or serial.
3. Identify shared contracts, such as schema, exports, and generated files, and keep them with the main session.
4. Write a concurrency group into every row; mark serial rows `serial` and state why.
5. Start every unit of a group in the same turn, each with one bounded objective and its owned paths.
6. Collect results, take over any unit that returned nothing usable instead of relaunching it, and record why.
7. Run one validation pass for the batch, then merge the successful units and requeue the failed ones with the reason.

## References

- Rules: [concurrency](../../rules/workflow/concurrency/rule.md), [authorization](../../rules/workflow/authorization/rule.md)
- Reference: [concurrency](../../references/workflow/concurrency/reference.md)
- Skills: [workflow](../workflow/SKILL.md), [code-pre-push](../code-pre-push/SKILL.md), [workflow-intake](../workflow-intake/SKILL.md)

## Done criteria

- Every row names its group, and no group holds two units editing one path
- One validation pass covers the whole batch
- Failed units are back on the board with a reason

## Failure handling

- Paths overlap and no worktree isolation is available: run serial and say so instead of risking a conflict.
- A unit's result is unusable: take it over in the main session and note the takeover in the commit message.
