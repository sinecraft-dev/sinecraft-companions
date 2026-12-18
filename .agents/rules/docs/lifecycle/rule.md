# rule

Knowledge base: [reference.md](../../../references/docs/lifecycle/reference.md)

## Scope

The documents a project must produce across its lifecycle, the stage that triggers each one, and the owner who keeps it current. Document types, single source of truth, and voice belong to [writing](../writing/rule.md); the conditions for turning one of these artifacts into a template belong to [template](../template/rule.md).

## Document set

| Category | Produced when | Owner | Minimum content |
| ---- | ---- | ---- | ---- |
| Requirement spec | Before implementation starts | Requester | Source and stakeholder, value and necessity, scope with a not-doing list, acceptance, priority |
| High-level design | Before a change crosses modules or alters an external contract | Architect | Boundaries, layer and module responsibilities, external contracts, key decisions |
| Detailed design | Before work splits into several units or changes an outward contract | Module owner | Data model, interfaces, state transitions, failure paths, unit-level decisions |
| Test plan | Before implementation starts | Test owner | Scope and non-goals, environment and data, case matrix, regression set, exit criteria, risks |
| Test report | Before release | Test owner | Version and commit, environment, pass and fail counts, failed cases, uncovered areas, conclusion |
| Release notes | With every release tag | Release owner | Version and date, added, changed, fixed, removed, breaking changes and migration, known issues |
| Runbook | Before the first deployment | Operations owner | Services and ports, start and stop, health checks, backup and restore, common failures, rollback, escalation |
| Retrospective | When a batch or release closes | Batch owner | Planned against shipped, what blocked, actions with owners and queue rows |

## Timing

- A document lands in the same commit as the change it describes, or earlier.
- A test plan exists before implementation starts; a test report exists before release.
- A release note exists before the tag it describes is cut.
- The acceptance record is the only document written after its run; it names the commands and outputs it observed.

## Ownership

- Every document names one owner from the table above.
- Every document carries the version or commit it is true for.
- The owner updates the document when the described system changes.
- A document without an owner is assigned one or archived before the next batch starts.
- An owner nobody can name means the document is deleted rather than kept as decoration.

## Currency

- Write the current state; history belongs to [notes](../../../notes/note.md) and `CHANGELOG.md`.
- A document that stops being true is replaced by a link to its successor or deleted.
- Reasoning worth keeping becomes a note under `.agents\notes\archived`.
- Every index that listed a removed path is updated in the same change.

## Minimum content

- Every document carries the category fields in its Minimum content cell and nothing beyond them.
- One page per category; split a document that outgrows one page.
- No placeholder survives into a committed document.
- Every document states the observable signal that closes its stage.

Skill entry point: [skills/docs/SKILL.md](../../../skills/docs/SKILL.md). Category index: [rule.md](../rule.md).
