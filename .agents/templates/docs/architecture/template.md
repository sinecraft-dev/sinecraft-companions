# template

Governing rule: [rules/docs/writing/rule.md](../../../rules/docs/writing/rule.md)

## Purpose

`docs\architecture.md` and the architecture notes of individual modules. The document answers: what the system consists of, where its boundaries are, how data flows, and why it is shaped this way.

## Skeleton

```markdown
# Architecture

## Overview

<One sentence: what the system is and which problem it solves>

## Goals and non-goals

- Goals: <capabilities to deliver>
- Non-goals: <work explicitly out of scope>

## Layers

| Layer | Responsibility | Directory |
| ---- | ---- | ---- |
| <layer name> | <responsibility> | `<path>` |

## Data flow

1. <Entry: where a request or event comes from>
2. <Processing: which core modules it passes through>
3. <Storage or output: where the result lands>

## Key decisions

| Decision | Rationale | Alternative |
| ---- | ---- | ---- |
| <decision> | <why> | <rejected option and why> |

## Extension points

- <where to extend, and which convention to follow>

## Maintenance

- <which sections must be updated whenever the architecture changes>
```

## Placeholders

| Placeholder | Description |
| ---- | ---- |
| `<One sentence: ...>` | Thirty words or fewer, naming the problem domain |
| `<layer name>` / `<responsibility>` | One row per directory, matching the real tree |
| `<decision>` | One decision per row, with rationale and rejected alternative |

## Filling instructions

- Describe the current architecture only, never its history
- The layer table must match the real directories
- Write the data flow as a numbered list with one sentence per step
- Keep key decisions to ten or fewer; split longer lists into a separate document
- Remove every placeholder and annotation before committing
