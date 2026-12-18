# rule

Knowledge base: [reference.md](../../../references/workflow/intake/reference.md)

## Scope

Every request arrives from a person, in chat or in an issue. This rule decides where it is recorded and when implementation may start.

## Files

| File | Holds |
| ---- | ---- |
| [task queue](../../../queue/task.md) | Every request, one row each, with order and state |
| [confirmation queue](../../../../CONFIRM.md) | Open questions only; the [confirmation rule](../confirmation/rule.md) governs what enters and how an answer leaves |

Both are living lists, not decisions; the notes beside them record why the process exists.

## One queue

- The queue sits at one fixed path with a fixed name. A dated copy, a per-batch copy, or a second queue file is prohibited.
- The queue is version controlled; a request that exists only in chat does not exist.
- The queue is not a note: it is a board of current work, and an answered item leaves it instead of moving to an archive state.

## Must

- Write a request into the queue before touching code: one row with an id, the subject, a one-sentence outcome, the affected paths, a priority, a state, and a concurrency group.
- Execute the queue in order; a completed row gets its commit hash and moves to `done` in the same commit.
- A row that cannot start without a person's choice goes to the confirmation queue under the [confirmation rule](../confirmation/rule.md), its state becomes `pending-confirmation`, and it names the `C-NNN` id; work continues with the next row that has no unresolved dependency.
- After a person answers, write the answer as a note, remove the confirmation row, and only then implement it.
- A new request that contradicts a queued one replaces the row and states which row it supersedes.
- Each row names exactly one request; a request bundling several outcomes is split before it is queued.

## Must not

- Start a task that only exists in chat.
- Put an assumed default into code while its row is `pending-confirmation`; either wait or record the assumption as an answered row.
- Keep the queue out of the same commit that changes the behaviour it describes.
- A row that produces a hard-to-reverse decision writes a note and names it in the row's Note cell, so the board links to the record instead of describing it.

## Done criteria

- Every behaviour change in a commit traces to a queue id
- No confirmation row is older than the work it blocks without a stated reason

Skill entry point: [skills\workflow-intake\SKILL.md](../../../skills/workflow-intake/SKILL.md). Category index: [rule.md](../rule.md).
