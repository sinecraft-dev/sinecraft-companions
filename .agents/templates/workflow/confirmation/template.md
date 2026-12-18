# template

Governing rule: [rules/workflow/confirmation/rule.md](../../../rules/workflow/confirmation/rule.md)

## Purpose

Two artifacts, one question: the living confirmation queue at `CONFIRM.md` and `CONFIRM.zh.md` in the repository root — one table, both languages in step, open questions only — and the note that replaces a row once a person answers. A row stays short enough to scan; the concrete values a person needs in order to answer live in its options cell, not in a separate document.

## Skeleton — confirmation queue

```markdown
# Confirmations

English | [中文](CONFIRM.zh.md)

The single place a person answers questions. One file, one table, no dated copies: every open question lives here until it is answered.

## How to answer

- Reply in chat with the id and the option, for example `C-015 option A`, or write the choice into the state cell as `confirmed: A | <who> | <YYYY-MM-DD> | <note>`.
- An answered row leaves this file in the same commit that records the answer as a note under `.agents/notes/`.
- The blocked task stays on the [task board](.agents/queue/task.md) and names the id.

## Open

| ID | Task | Question | Options | Cost of waiting | How to answer | State |
| ---- | ---- | ---- | ---- | ---- | ---- | ---- |
| C-001 | T-002 | <what must be decided> | A default = (recommended) <concrete values, files, and screen behaviour>; B <concrete values> | <what stays broken or blocked> | Reply `C-001 option A`, or edit the state cell | pending-confirmation |

## Closed

Answered rows never stay here. Each answer becomes a note:

- Decision records: [.agents/notes](.agents/notes/note.md)
```

## Skeleton — answer note

```markdown
# <Topic>

## Context

<Who asked what, and which confirmation id it carried>

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| <chosen option, with its concrete values> | <what it buys> | <what it gives up> |
| <rejected option> | <what it would have bought> | <why it lost> |

## Decision

<The answer, in one sentence, carrying the exact values that were chosen>

## Consequences

- <What becomes fixed>
- <What is now ruled out>

## Validation

<The check that proves the implementation matches the answer>
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `C-NNN` | Next free number, unique across both language files |
| `T-NNN` | The blocked row in the task queue |
| `<what must be decided>` | One sentence a person can answer without opening another file |
| `<concrete values>` | Field names, defaults, affected files, screen behaviour; a bare `default` or `recommended` is a defect |
| `<what stays broken or blocked>` | The cost of not answering, in one sentence |
| `<YYYY-MM-DD>` | The day the person answered, in the state cell |

## Filling instructions

- Write the recommendation as option A and say in words that it is the recommendation
- Every option carries its content, not just its label; an options cell without numbers, field names, or file paths is too thin to answer
- The options cell is the executable form of option A: field names, values, formulas, interface wording, and what is explicitly left untouched
- The state cell starts as `pending-confirmation`; the checker refuses a blocked task row whose id is missing here
- Keep the id set identical in `CONFIRM.md` and `CONFIRM.zh.md`; the checker compares them
- Delete a row in both files in the same commit that writes its note
- Remove every placeholder and angle bracket before committing
- When fewer than three questions are open, also ask them in chat — the id, each option's label, and its concrete content in one line; the queue remains the record
