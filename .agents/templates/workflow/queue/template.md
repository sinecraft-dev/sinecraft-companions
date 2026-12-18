# template

Governing rule: [rules/workflow/intake/rule.md](../../../rules/workflow/intake/rule.md)

## Purpose

`.agents\queue\task.md`. The board holds current work; a row is deleted only by being closed as `done`.

## Skeleton

```markdown
| ID | Priority | Subject | Outcome | Paths | Group | State | Note |
| ---- | ---- | ---- | ---- | ---- | ---- | ---- | ---- |
| T-001 | P1 | <one line> | <what is true when the row closes> | <path>, <path> | <group or serial> | todo | |
| T-002 | P2 | <one line> | <outcome> | <path> | serial | pending-confirmation | C-001 |
| T-003 | P1 | <one line> | <outcome> | <path> | ui | done | <commit sha> |
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `T-NNN` | Next free number; ids are never reused |
| `<one line>` | The subject, not a sentence |
| `<what is true when the row closes>` | An observable state, so completion is not a judgement |
| `<path>` | Repository-relative path, comma separated when several |
| `<group or serial>` | The concurrency group; `serial` carries a reason in the subject |
| `C-NNN` | The confirmation id, present only while parked |
| `<commit sha>` | Short hash, present only when `done` |
| `<note path>` | The decision note a row produced, when the choice is hard to reverse |

## Filling instructions

- One row per request, one outcome per row; split a request that bundles several
- State is one of `todo`, `in-progress`, `pending-confirmation`, `done`
- A `pending-confirmation` row always names a `C-NNN` id that exists in both confirmation files
- A `done` row carries the commit hash and stays on the board
- Remove every placeholder and angle bracket before committing
