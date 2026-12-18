---
name: workflow-requirement
description: Turn a new idea or request into a one-page requirement record that passes the necessity gate. Use when a request must be judged before it is queued.
---

# skill

## When to use

A new idea, request, or complaint arrives and its value, scope, or acceptance must be settled before it becomes a queue row. A change arrives to a requirement already recorded.

## Inputs

- The request text, its source, and the person who decides
- The affected paths, and any row or record it supersedes
- The current task queue and confirmation entry

## Steps

1. Copy the skeleton from [the requirement template](../../templates/workflow/requirement/template.md) into `.agents/notes/proposed/feature/` as one record.
2. Fill the source, stakeholder, one-sentence outcome, and problem statement.
3. Answer the four necessity questions under [the requirement rule](../../rules/workflow/requirement/rule.md); record the rejected alternative and its cost.
4. Write the in and out scope lists, then one acceptance line per in item: an observable result, command, or screen state.
5. Assign `P0`-`P3` under [the authorization rule](../../rules/workflow/authorization/rule.md), and state the interruption cost for a `P0`.
6. Pass the record through the necessity gate: all four answers filled, scope split, acceptance observable.
7. Register the row with [the intake skill](../workflow-intake/SKILL.md), linking the record and naming the priority and paths.
8. When a gate answer is missing, keep the row out of the queue, or leave it at `P3` and record the missing fact.
9. When a requirement changes, write a new record naming the superseded row, and re-run necessity, scope, and acceptance.

## References

- Rule: [rules/workflow/requirement/rule.md](../../rules/workflow/requirement/rule.md)
- Knowledge base: [references/workflow/requirement/reference.md](../../references/workflow/requirement/reference.md)
- Template: [templates/workflow/requirement/template.md](../../templates/workflow/requirement/template.md)
- Skills: [workflow](../workflow/SKILL.md), [workflow-intake](../workflow-intake/SKILL.md), [workflow-confirmation](../workflow-confirmation/SKILL.md)

## Done criteria

- The record carries all four necessity answers and the rejected alternative
- Scope is two lists, in and out, with one acceptance line per in item
- Acceptance names an observable result, command, or screen state
- The queue row exists, links the record, and names its priority and affected paths
- A rejected or deferred requirement has a recorded reason, not only a chat reply

## Failure handling

- The four answers cannot be written yet: keep the row out of the queue, mark it blocked, and name the missing fact.
- The decision belongs to a person: park it under [the confirmation rule](../../rules/workflow/confirmation/rule.md) with its options, rather than inventing a necessity answer.
- The request is a question, not a requirement: answer it and write no record.
