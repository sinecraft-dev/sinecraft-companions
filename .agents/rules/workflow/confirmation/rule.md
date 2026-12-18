# rule

Knowledge base: [reference.md](../../../references/workflow/confirmation/reference.md)

## Scope

Every question a person must answer before implementation may start, and every answer once it is given.

Use this rule for missing objectives and explicit permission. Use the [council rule](../council/rule.md) when several viable technical routes compete; the council selects a route, while the input recorded here supplies intent or authorization. A suggestion, a ballot, silence, or a recommended option is never authorization.

## Files

| File | Holds | Lifetime |
| ---- | ---- | ---- |
| [CONFIRM.md](../../../../CONFIRM.md) and [CONFIRM.zh.md](../../../../CONFIRM.zh.md) | Open questions only, one row each, both languages in step | A row leaves when answered |
| [task queue](../../../queue/task.md) | The blocked row, carrying the confirmation id | Until implemented |
| `.agents\notes\<state>\<type>\<topic>.md` | One answered question per note | Permanent |

The confirmation queue is one fixed pair at `CONFIRM.md` and `CONFIRM.zh.md` in the repository root, in two languages. There is no second confirmation file, no per-batch copy, and no dated variant; a person looking for open questions looks there and nowhere else. Both files are version controlled. A question that exists only in chat does not exist.

## One entry only

- Every open question goes into `CONFIRM.md` and `CONFIRM.zh.md` in the same commit, with the same ids.
- A new batch adds rows; it never creates a second file, and never a file under `.agents\notes\`.
- The two files carry the same id set; `scripts/check-workflow.ps1` fails when they diverge.
- A row answered in one language is deleted from both.

## What must be confirmed

- A name or term a reader sees that the project glossary also defines.
- A change to stored data: schema, field meaning, id format, formula semantics.
- Two live options whose wrong pick costs more than one file or more than thirty minutes of rework.
- Anything the person marked as theirs to decide.

Every other choice is made by the implementer, and the task row states the assumption in one sentence including the values used.

## Entry format

- One question per row, carrying: id `C-NNN`, blocked task id, subject, options, cost of not answering, how to confirm, state.
- Every option states its content: field values, default numbers, affected files, and what the interface shows. A bare `default` is a defect.
- Option A is written as the executable form of the decision: field names, values, formulas, interface wording, and what is explicitly left untouched. A row whose answer needs the code open beside it is a defect.
- The first option is the recommendation, and the row says so in words rather than relying on column order.
- The row states what breaks when the answer never comes, so the cost of waiting is visible.
- State is `pending-confirmation` while open. A confirmed row never stays in this table.

## How a person confirms

- Reply in chat naming the id and the option, for example `C-015 option A`.
- Or edit the row and replace its state with `confirmed: A | <who> | <YYYY-MM-DD> | <note>`; the implementer finishes the move.

## Direct ask while the set is small

- While fewer than three questions are open, ask them out loud in the same turn the rows are opened: name each `C-NNN`, each option's label, and that option's concrete content in one line, so the answer needs no file reading.
- Ask once per turn and cover every open item in that one ask; a second round trip for a second question wastes the turn.
- The written row stays authoritative. The direct ask repeats the entry, it never replaces it: a question that exists only in chat still does not exist, and the row is what the next session reads.
- Three or more open items are left to the entry alone; do not paste the whole queue into chat. Name only what changed since the last ask.
- The answer arrives as `C-NNN option X`, or as prose that names the id; either way the row and the note are finished as below.

## After an answer

- Write the answer into a note under `.agents\notes\`: `implemented` when the code already matches, `proposed` when it lands later.
- Delete the confirmation row in the same commit as that note.
- Set the blocked task row to `todo`, or to `done` when the answer merely confirmed what already shipped.
- Record the rejected option in the note, so the same question is not asked twice.

## Must not

- Implement a row while its question is open, or park an assumed default and call it answered.
- Leave an answered row in the confirmation queue as history; the note carries the history.
- Ask a question whose options are not written out, or whose default content is left to the reader.
- Open a second row for an open question; amend the existing row instead.

## Done criteria

- Every `pending-confirmation` task row names an existing `C-NNN` id
- Every `C-NNN` row carries concrete option content and a cost of not answering
- No answered question remains in the queue, and each answer has a note
- With fewer than three open questions, each one was also asked in chat by id and option label

Validation: `pwsh scripts/check-workflow.ps1` fails on a queue row with fewer than seven columns, on an options cell without option A, on a row with no cost of waiting, on divergent id sets, and on a blocked task row naming a missing id.

Skill entry point: [skills\workflow-confirmation\SKILL.md](../../../skills/workflow-confirmation/SKILL.md). Category index: [rule.md](../rule.md).
