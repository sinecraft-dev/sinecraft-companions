# reference

Rule: [rule.md](../../../rules/workflow/review/rule.md)

## Authoritative sources

- Michael Fagan, "Design and code inspections to reduce errors in program development": formal inspection stages and the defect data behind them
- Watts Humphrey, "A Discipline for Software Engineering": defect cost by development stage
- Karl Wiegers, "Peer Reviews in Software": review types, preparation, and the record a review keeps
- Google engineering practices, code review guidance: small changes, named reviewers, review latency
- ATAM (Architecture Tradeoff Analysis Method): scenario-driven design review

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Review trigger | The event that makes a review mandatory, such as a contract change or a new document |
| Review input | The artifacts a reviewer must have open to judge a change |
| Verdict | Pass, or fail with the failing clause named, written into the queue row |
| Open item | A defect or question that becomes its own queue row |
| Approval by change type | Who signs off: a person for rules and structure, the path owner for code, both sides for a shared contract |
| Blocking item | An open item that prevents the change from landing |
| Review evidence | The verdict and the checked conditions left in the queue row |

## Why review before landing, not after release

- A defect costs more at every later stage; inspection removes it while the change is still local
- A test proves a behaviour, not that the behaviour follows the rule the author was supposed to read
- A reviewer who owns the path accepts the risk, so responsibility has a name

## Why evidence lives in the queue row

- The queue row is the single status source; a verdict left in chat disappears with the session
- An open item written as a row is schedulable; a TODO comment in the diff is not
- Evidence names what was already checked and what would have failed, so a second review is cheap

## Common pitfalls

- Reviewing without the owning rule open, so comments argue from taste
- Approving one's own change because no second reader was available
- Leaving TODOs in the diff instead of queue rows
- Repairing a rejected change inside the review, so the queue row no longer describes what was reviewed
- Treating document review as proofreading while the structure is wrong
- Reviewing a page without its ten-section specification, then discovering the missing states later
- Calling a review done when only the diff was read and never the design it implements

## Recommended ecosystem

- Code review: pull requests, `.github\CODEOWNERS` assignment, `skills\code-review`
- Document review: `skills\docs-review`, `pwsh scripts/check-docs.ps1`
- Interface review: `skills/ui-review`, `skills/code-review`
- Design review: the layers in `rules\docs\design`, decisions kept as notes under `.agents\notes`

## Sources

- Fagan, "Design and code inspections to reduce errors in program development", IBM Systems Journal
- Humphrey, "A Discipline for Software Engineering", defect cost by phase
- Wiegers, "Peer Reviews in Software: A Practical Guide", review types and evidence
- Google, engineering practices documentation, code review guidance
- Bass, Clements, Kazman, "Software Architecture in Practice", ATAM
