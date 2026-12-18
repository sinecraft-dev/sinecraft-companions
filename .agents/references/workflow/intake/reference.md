# reference

Rule: [rule.md](../../../rules/workflow/intake/rule.md)

## Authoritative sources

- David J. Anderson, "Kanban": flow, explicit policies, and limiting work in progress
- Lean Software Development: queueing theory applied to development, little's law as the reason a long queue delays everything
- GitHub and GitLab documentation on issue intake: one item per issue, labels as state
- Conventional Commits: the commit message as the traceable link from a row to a change

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Board | The single list of current work, one row per request |
| Flow | Work moving from `todo` to `done` without returning to the same state |
| Little's law | Average lead time equals work in progress divided by throughput |
| Batch | A set of rows finished and validated together |
| Traceability | A row id appearing in the commit that closes it |
| Living list | A document whose rows are deleted or closed, unlike an append-only record |

## Why one fixed board

- A dated or per-batch list splits the truth: two files disagree and neither is authoritative
- A board with a fixed path can be linked from rules, checked by a script, and read by a person who has not seen the session
- Deleting a closed row destroys the audit trail; keeping it as `done` costs one line

## Common pitfalls

- Queue rows with no outcome, so completion is a judgement call
- Bundling several outcomes in one row, which hides partial completion
- Keeping the board outside version control, so the next session starts blind
- Letting a row sit in `in-progress` across sessions with no note
- Copying the board into a note, so the two drift
- Treating the board as a backlog: it holds current work, not every idea

## Recommended ecosystem

- Trackers: GitHub Issues and Projects, Linear, Jira
- Local board: one Markdown table under `.agents\queue`
- Automation: a checker that validates columns and cross-references, plus a commit trailer naming the row
