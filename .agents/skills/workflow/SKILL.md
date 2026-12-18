---
name: workflow
description: Route any incoming request through the task board and the confirmation queue before coding, and split the work into parallel units. Use when a request arrives, before any code changes.
---

# skill

## When to use

Every request, before any code change, including a one-line fix. This is the first skill to read, because it decides whether the work may start at all.

## Inputs

- The request text, and any earlier board rows it supersedes
- The current board and the confirmation queue

## Steps

1. Read the [task board](../../queue/task.md) and the [confirmation queue](../../../CONFIRM.md).
2. Decide authorization under [the authorization rule](../../rules/workflow/authorization/rule.md): a described problem is analysed and queued, and code changes only after an explicit instruction.
3. A request that is a new idea rather than a defect runs through [workflow-requirement](../workflow-requirement/SKILL.md) first: one page, the necessity gate, and scope with an explicit not-doing list; a failed gate ends as `P3` or a rejection instead of a row.
4. Split the request so each row carries exactly one outcome; give the new rows an id, a priority (`P0` to `P3`), the affected paths, and a concurrency group. When the split clears the threshold in [the concurrency rule](../../rules/workflow/concurrency/rule.md), start those units in this turn; otherwise write `serial` and one reason.
5. If a row cannot start without a person's choice, park the question under the [confirmation rule](../../rules/workflow/confirmation/rule.md), mark the row `pending-confirmation` with its `C-NNN` id, and continue with other ready rows.
6. Execute ready rows in board order, in parallel inside a concurrency group, serial across overlapping paths.
7. On completion, write the commit hash into the row, set it `done`, and remove any confirmation row it answered.
8. Before the work is called done, follow [review](../../rules/workflow/review/rule.md): a design, a cross-module change, or a document enters review with its evidence and approver written down. A release follows [release](../../rules/workflow/release/rule.md): pre-release checks, observation window, rollback judgment, and the release record.
9. Validate once per batch: build, self-test, and the gates for the touched layers.

## References

- Rules: [authorization](../../rules/workflow/authorization/rule.md), [intake](../../rules/workflow/intake/rule.md), [confirmation](../../rules/workflow/confirmation/rule.md), [concurrency](../../rules/workflow/concurrency/rule.md), [review](../../rules/workflow/review/rule.md), [release](../../rules/workflow/release/rule.md)
- Skills: [workflow-intake](../workflow-intake/SKILL.md), [workflow-confirmation](../workflow-confirmation/SKILL.md), [workflow-concurrency](../workflow-concurrency/SKILL.md), [workflow-requirement](../workflow-requirement/SKILL.md), [project-rule-sync](../project-rule-sync/SKILL.md)

## Done criteria

- No code changed without an explicit instruction, and every row carries a priority
- Every behaviour change in this session traces to a board id
- No coding happened on a row that is still `pending-confirmation`
- The batch ends with one validation pass

## Failure handling

- The request is purely conversational: answer without writing a row.
- The board is missing or malformed: recreate it from [the template](../../templates/workflow/queue/template.md) before doing anything else.
