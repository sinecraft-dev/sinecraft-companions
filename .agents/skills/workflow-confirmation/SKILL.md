---
name: workflow-confirmation
description: Turn an answered confirmation row into a note and unblock the queued task. Use when a person answers an open question, or when a new question must be parked.
---

# skill

## When to use

A row must be parked because a person has to choose, or a person has answered a parked row.

## Inputs

- The blocked task id and the question, when parking
- The chosen option and any note from the person, when answering

## Steps

1. Park: apply [the confirmation rule](../../rules/workflow/confirmation/rule.md) to decide whether the question belongs in the queue at all; a reversible choice is the implementer's call.
2. Write the row into [CONFIRM.md](../../../CONFIRM.md) and [CONFIRM.zh.md](../../../CONFIRM.zh.md) with the same id, concrete option content, the cost of waiting, and the state.
3. Point the task row at the id and set it `pending-confirmation`.
4. When fewer than three questions are open, ask them in the same turn: `C-NNN` plus each option's label and its concrete content in one line, every open item in one ask. The written row stays the record.
5. Answer: write one note under `.agents\notes\` with the decision, the rejected option, and the reason; use `implemented` when the code already matches and `proposed` when it lands later.
6. Delete the confirmation row from both files in the same commit, and set the task row to `todo` or `done`.
7. Run `pwsh scripts/check-workflow.ps1` and confirm the id sets match and no blocked row lost its id.

## References

- Rules: [confirmation](../../rules/workflow/confirmation/rule.md), [intake](../../rules/workflow/intake/rule.md)
- Template: [confirmation](../../templates/workflow/confirmation/template.md), [note](../../templates/agent/note/template.md)
- Skills: [agent-notes](../agent-notes/SKILL.md), [workflow](../workflow/SKILL.md), [workflow-intake](../workflow-intake/SKILL.md)

## Done criteria

- Both confirmation files carry the same id set
- Every answered question has a note naming the rejected option
- No blocked task row names a missing id
- With fewer than three open rows, each was asked in chat by id and option label

## Failure handling

- The person answers ambiguously: keep the row open and restate the options with their concrete content instead of picking one.
- The answer arrives in chat only: record it in the note and delete the row in the same commit, so the queue never keeps history.
