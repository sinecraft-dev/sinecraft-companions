# note

Layer index for decision records. The state lives in the directory, the type in the subdirectory, and the decision in the file.

[Council records](../council/records/records.md) own proposals, ballots, dissent, and route selection. A note links the relevant round and records rationale, consequences, and implementation validation without copying its vote table. [Host memory](../rules/agent/memory/rule.md) is an optional retrieval aid, not this decision archive.

## States

| State | Directory | Meaning |
| ---- | ---- | ---- |
| Proposed | `proposed\` | Decided in principle, not yet in the repository |
| Implemented | `implemented\` | Merged and currently true |
| Rejected | `rejected\` | Considered and refused; the reason is the value |
| Archived | `archived\` | Superseded by a later decision, kept for the record |

## Types

| Type | Directory | Covers |
| ---- | ---- | ---- |
| Architecture | `architecture\` | Structure, boundaries, technology choices |
| Bug fix | `bug-fix\` | Root cause, chosen remedy, prevention |
| Feature | `feature\` | Scope, alternatives, delivery constraints |
| Process | `process\` | Conventions, review flow, tooling |
| Simplification | `simplification\` | Removed code, duplication, dead abstractions |
| Testing | `testing\` | Coverage strategy, test tooling, data handling |

## Conventions

- Path: `notes\<state>\<type>\<topic>.md`
- One decision per file; the file name states the subject only.
- Current work is not a note: requests live on the [task board](../queue/task.md), open questions in [CONFIRM.md](../../CONFIRM.md), and [council participation](../council/participation.md) carries suggestions and voting guidance.
- Empty directories keep a `.gitkeep` so the structure survives a clone.
- Authoring rule: [rules\agent\note\rule.md](../rules/agent/note/rule.md).
- Template: [templates\agent\note\template.md](../templates/agent/note/template.md).
