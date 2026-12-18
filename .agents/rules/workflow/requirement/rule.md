# rule

Knowledge base: [reference.md](../../../references/workflow/requirement/reference.md)

## Scope

A new requirement, from its first statement until its row is ready for the task queue, before implementation is authorized.

## Record

- Write one record before the requirement reaches the queue: the source, the stakeholder, one sentence naming the outcome, and the affected paths.
- Name the source and the stakeholder; a requirement with no named owner stays out of the queue.
- Keep the record in the requirement template; the queue row links to it instead of repeating it.
- Split a statement that carries two outcomes into two records.
- Enter the queue under [the intake rule](../intake/rule.md) only after the record below is filled.

## Necessity

- Answer four questions before the row becomes implementation-ready: what breaks or is lost if the work is not done, who needs it and how often, which cheaper alternative exists, and why now.
- Record the rejected alternative with the cost that made it lose.
- Leave the row at `P3` when an answer is empty or asserts a preference instead of an outcome.
- Refuse the requirement when no answer survives, and record the refusal with its reason.

## Scope

- Write the scope as two lists, in and out; a path list is the impact list, not the scope.
- Name in the out list what stays untouched and why it can wait.
- Mark each in item with the acceptance item that proves it.
- Split a record whose in list cannot ship in one batch.

## Acceptance

- Write the acceptance criterion before implementation starts; it names an observable result, a command, or a screen state.
- Replace every adjective with the value it stands for: a count, a threshold, a state.
- Carry the same line into the acceptance evidence cell of the completed row.

## Priority

- Assign `P0`-`P3` under [the authorization rule](../authorization/rule.md) before the row runs.
- State the interruption cost in a `P0` record: which row it displaces and why waiting is impossible.
- Rewrite the record when the priority changes; never renumber silently.

## Change

- Keep the original record when a requirement changes; write a new record naming the one it supersedes.
- Re-run the necessity, scope, and acceptance sections for the new record.
- Re-check every dependent row and stored artifact that cites the superseded outcome.

Skill entry point: [skills/workflow-requirement/SKILL.md](../../../skills/workflow-requirement/SKILL.md). Category index: [rule.md](../rule.md).
