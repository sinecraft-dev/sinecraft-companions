# rule

Category index for how work enters the repository and in what order it runs.

| Topic | Link | Covers |
| ---- | ---- | ---- |
| Authorization | [Authorization](authorization/rule.md) | Analysis until the person asks for implementation, queue discipline, priority levels |
| Branch | [Branch](branch/rule.md) | When to branch, naming, lifetime, cleanup after merge, and default-branch protection |
| Requirement | [Requirement](requirement/rule.md) | One-page need, necessity gate, scope, acceptance, priority, and change before a queue row exists |
| Intake | [Intake](intake/rule.md) | Requirement to task pool to confirmation queue to execution order |
| Confirmation | [Confirmation](confirmation/rule.md) | Which questions park, how a row is written, how a person answers, and where the answer goes |
| Council | [Council](council/rule.md) | Consequential route selection: represented seats, evidence, quorum, ballots, dissent, and blocked outcomes |
| Identity | [Identity](identity/rule.md) | Commit and pull request identity: one authorized account, no impersonation |
| Concurrency | [Concurrency](concurrency/rule.md) | Splitting one requirement into parallel units and merging results |
| Management | [Management](management/rule.md) | Milestones as verifiable deliverables, risk register, estimates, and retrospectives |
| Review | [Review](review/rule.md) | When a design, a change, or a document is reviewed, what evidence the review leaves, who approves |
| Release | [Release](release/rule.md) | Pre-release checks, observation window, rollback judgment and steps, where the release record goes |

## Scope

These rules bind every session, including a single-line fix. They sit above the language and UI rules: a change that skips intake is a process violation even when the code is correct.

## Conventions

- Path: `rules\workflow\<topic>\rule.md`
- Adding a topic requires updating this index and the project path and file tables
- Council deliberation complements the confirmation queue: the council selects a technical route, while required intent or permission stays in a `C-NNN` row
- Enforced by `scripts/check-workflow.ps1`
