# reference

Rule: [rule.md](../../../rules/docs/lifecycle/rule.md)

## Scope

Why a lifecycle document set is worth its cost, what a document below the minimum looks like, and where each artifact's job ends.

## Why the set exists

- Traceability: a later reader finds the requirement, the design, and the acceptance evidence for a behavior without replaying the commit history.
- Reproducibility: a test report names the version, environment, and commands, so a failure is re-run instead of re-debated.
- Handover: a runbook and a design document let a person who did not build the system start, stop, and repair it.
- Cost: a document written at its stage takes minutes; the same document reconstructed later takes a meeting.

## Minimum viable document

A stage that cannot afford the full artifact still writes three items: the owner, the current state, and the signal that closes the stage. Anything shorter hides work instead of recording it. The minimum grows only when a reader asks a question the current text cannot answer.

## Writing after the fact

Reconstruction loses the alternatives that were rejected, the failures that appeared during the run, and the environment that produced the numbers. A test report written from memory is not evidence, and a runbook written after an outage encodes the last incident rather than the service. The rule therefore places each document at its stage, and lets the acceptance record follow its run because that record cites commands and outputs rather than plans.

## Division of labor

| Artifact | Question | Location |
| ---- | ---- | ---- |
| Lifecycle document | What must exist at this stage, and who owns it | The document set in the rule |
| ADR | Why a hard choice was made, and what was rejected | `docs\decisions.md` |
| CHANGELOG | What changed for a user, per version | `CHANGELOG.md` |
| Acceptance record | What one run observed | [test report template](../../../templates/docs/test-report/template.md) |
| Note | Which decision was made, and its consequences | [notes](../../../notes/note.md) |

## Common pitfalls

- The test plan is written after the tests, so the cases describe what was run rather than what must pass.
- Release notes copy commit subjects, so a user cannot tell what changed for them.
- The runbook is written after the first outage and covers that outage only.
- A retrospective lists feelings and no owner, so its actions never enter the queue.
- The requirement and the design share one file, so neither can be approved alone.

## Sources

| Source | Use |
| ---- | ---- |
| ISO/IEC/IEEE 29119 | Test plan, case, and report fields |
| ISO/IEC/IEEE 12207 | Lifecycle stage boundaries and artifacts |
| Keep a Changelog 1.1.0 | Release note sections |
| Semantic Versioning 2.0.0 | Version numbers named by release notes |
| Nygard, "Documenting Architecture Decisions" | ADR boundary against lifecycle documents |
| Google SRE Workbook | Runbook and postmortem content |
| Diátaxis | Document type split referenced by the writing rule |
| docs-as-code | Documents committed with the code they describe |
