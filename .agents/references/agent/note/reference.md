# reference

Rule: [rule.md](../../../rules/agent/note/rule.md)

## Authoritative sources

- Michael Nygard, "Documenting Architecture Decisions": the original architecture decision record, one decision per record, immutable once accepted.
- MADR (Markdown Architectural Decision Records): the template family with context, considered options, and consequences.
- RFC and ADR practice in open-source projects: proposals, review, and an accepted or rejected end state.
- Diátaxis explanation quadrant: records of reasoning are explanation, not reference or how-to.

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Decision | A choice between options that constrains later work |
| Rejected option | An alternative that was live at decision time; recording it prevents a repeat |
| Consequence | The cost accepted along with the choice |
| Immutability | An accepted record is superseded, never silently rewritten |
| Superseding note | A newer record that links and overrides an older one |
| Traceability | The link from the record to the code or rule it produced |

## Common pitfalls

- Notes that restate code, so the record rots the moment the code changes
- Several decisions in one note, so superseding one drags the others with it
- Requirements smuggled into a note, leaving two authorities for the same rule
- Rewritten history, where the original reasoning disappears and the record proves nothing
- A note that records what was done but never why, which is the only part a reader cannot recover
- Proposals left in `proposed` after the work landed, so the state misleads

## Recommended ecosystem

- Formats: Nygard ADR, MADR, Y-Statement ("In the context of X, facing Y, we decided Z, to achieve W, accepting V")
- Tooling: `adr-tools`, `log4brains`, Backstage ADR plugins
- Process: Architecture Advice Process, design docs with an approval step
