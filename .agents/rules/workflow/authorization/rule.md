# rule

Knowledge base: [reference.md](../../../references/workflow/authorization/reference.md)

## Scope

Every request, from a one-line complaint to a full feature, and the decision of whether code may change in this session.

## Analysis first

- A request that describes a problem, asks a question, or points at something that looks wrong is an analysis request: read the code, name the cause, record it in the task queue, and report.
- Implementation starts only when the person asks for it, with an explicit instruction such as "fix it", "do it", "implement", or "commit".
- Without that instruction the session ends with queue rows and a written finding; no file outside `.agents/` changes.
- A complaint that names no cause gets an analysis row with the observation, the suspected cause, and the file to inspect; it never becomes a fix in the same turn.
- A question about correctness, reuse, completeness, or rule compliance is an analysis request even when the answer is obvious; it ends with queue rows and a written finding, never with edits.
- An analysis row changes only `.agents/`; a row whose path list is exactly `.agents` is an analysis row.

## Queue discipline

- Every row carries a priority: `P0` blocking or destructive, `P1` requested for this batch, `P2` queued, `P3` deferred.
- Rows run in priority order, then by id inside one priority. A `P1` batch finishes before a `P2` row starts.
- A new row never preempts a running row unless it is `P0`.
- A `P0` insertion states why it cannot wait and which row it interrupted; the interrupted row keeps its state and resumes afterwards.
- Work discovered while implementing another row becomes a new row, not an extra edit in the current one.

## Must

- Write the row before touching code, with priority, affected paths, and a one-sentence outcome.
- Run implementation that needs more than one commit on a task branch under the [branch rule](../branch/rule.md), not directly on `main`.
- State in the reply which rows this session implemented and which it only analysed.
- Leave an unimplemented finding as a row; a finding told only in chat is lost.

## Must not

- Start a fix because the problem is small, obvious, or adjacent to the current file.
- Bundle an unrequested fix into a requested change.
- Reorder the queue silently; a priority change is written into the row and mentioned in the reply.
- Read "this page looks bad" as permission to restyle the page.

## Done criteria

- Every changed behaviour traces to a row the person asked to implement
- Every requested row names its priority, and no `P2` row started while a `P1` row was open
- Analysis-only turns leave the working tree unchanged outside `.agents/`

Validation: `pwsh scripts/check-workflow.ps1` rejects a board row that names a missing confirmation id or a decision id with no record.

Skill entry point: [skills\workflow\SKILL.md](../../../skills/workflow/SKILL.md). Category index: [rule.md](../rule.md).
