---
name: workflow-intake
description: Record a request on the task board and park open questions in the confirmation queue. Use when a new requirement arrives or an answer unblocks a parked row.
---

# skill

## When to use

A new request arrives, a queued row needs splitting, or a person answers a confirmation item.

## Inputs

- The request text
- The rows it supersedes or depends on

## Steps

1. Open the [task board](../../queue/task.md); add one row per outcome with id, priority, subject, one-sentence result, affected paths, state, and concurrency group.
2. Decide authorization first under the [authorization rule](../../rules/workflow/authorization/rule.md): a described problem becomes an analysed row, not a fix.
3. Decide readiness under the [confirmation rule](../../rules/workflow/confirmation/rule.md); a row with a live design question goes into the [confirmation queue](../../../CONFIRM.md) with concrete options, and its state becomes `pending-confirmation` carrying the `C-NNN` id.
4. When an answer arrives, the [confirmation skill](../workflow-confirmation/SKILL.md) turns it into a note, deletes the question row, and sets the task row to `todo`.
5. While executing, flip the row to `in-progress`; on commit, record the hash and set it `done`.
6. A request that contradicts a queued row replaces it and names the superseded id.

## References

- Rules: [authorization](../../rules/workflow/authorization/rule.md), [intake](../../rules/workflow/intake/rule.md), [confirmation](../../rules/workflow/confirmation/rule.md)
- Template: [queue](../../templates/workflow/queue/template.md), [confirmation](../../templates/workflow/confirmation/template.md)
- Skills: [agent-notes](../agent-notes/SKILL.md), [workflow](../workflow/SKILL.md), [workflow-confirmation](../workflow-confirmation/SKILL.md)

## Done criteria

- One row per outcome; no bundled requests
- Every `pending-confirmation` row has a matching confirmation entry
- Completed rows carry a commit hash

## Failure handling

- The requirement is unclear: queue it as `pending-confirmation` with the ambiguity spelled out, rather than guessing.
