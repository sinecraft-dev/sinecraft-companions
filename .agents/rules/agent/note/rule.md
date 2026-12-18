# rule

Knowledge base: [reference.md](../../../references/agent/note/reference.md)

## Scope

Every file under `.agents\notes`, and the decision to record a decision at all.

## Layout

- Path: `.agents\notes\<state>\<type>\<topic>.md`
- States: `proposed`, `implemented`, `rejected`, `archived`
- Types: `architecture`, `bug-fix`, `feature`, `process`, `simplification`, `testing`
- A state or type directory is added only when a rule change needs it; an empty directory keeps a `.gitkeep`

## Scope boundary

- A note records a decision. Current work lives on the [task board](../../../queue/task.md), and an open question lives in [CONFIRM.md](../../../../CONFIRM.md).
- A living list under `notes\` is a defect: a list of in-flight work changes shape every day, which is the opposite of a record.

## Content

- One note records exactly one decision.
- A note answers three questions: why this option, what was given up, and how the result was validated.
- A note states conclusions; code, diffs, and logs are linked, never pasted.
- A note carries no requirement: anything binding belongs to a rule, and the note links it.
- A note written after implementation uses the present tense; a proposal states its preconditions explicitly.

## States

| State | Use |
| ---- | ---- |
| `proposed` | Decided in principle, not yet in the repository |
| `implemented` | Merged and currently true |
| `rejected` | Considered and refused; the reason is the value |
| `archived` | No longer current, kept for the record |

- A new note starts at `proposed`; it moves to `implemented` only after the change lands.
- A note never moves backwards; a reversed decision gets a new note that links the old one.

## Archiving

- Archiving moves the file and adds one line at the top naming the reason and the date.
- The original text is never rewritten, so the record keeps what was believed at the time.

## Naming

- The file name is the topic in lowercase ASCII with hyphens.
- The name states the subject only; the state and type live in the path, never in the file name.

Skill entry point: [skills\agent\SKILL.md](../../../skills/agent/SKILL.md). Category index: [rule.md](../rule.md).
