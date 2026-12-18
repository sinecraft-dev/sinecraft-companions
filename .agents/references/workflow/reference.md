# reference

Entry point to the workflow knowledge base. Rules live in `rules\workflow`, skills in `skills\workflow*`, the board in `queue\task.md`.

| Topic | Link | Content |
| ---- | ---- | ---- |
| Authorization | [Authorization](authorization/reference.md) | Analysis versus implementation, queue-jumping cost, priority levels, reading a request |
| Branch | [Branch](branch/reference.md) | Branch types, worktrees, rebase and cleanup commands, protection settings and their gaps |
| Intake | [Intake](intake/reference.md) | Kanban flow, WIP limits, why one board beats a per-batch list |
| Confirmation | [Confirmation](confirmation/reference.md) | Decision latency, option framing, question queues in review culture |
| Council | [Council](council/reference.md) | Represented interests, independent evidence, quorum, dissent, and mandate |
| Identity | [Identity](identity/reference.md) | Author and committer identity, where a foreign identity enters, why the manifest is versioned |
| Concurrency | [Concurrency](concurrency/reference.md) | Parallelism theory, disjoint work, batch validation cost |
| Requirement | [Requirement](requirement/reference.md) | Necessity before scheduling: cost of delay, MoSCoW, and what a requirement record must answer |
| Management | [Management](management/reference.md) | Milestones as evidence, risk-first ordering, estimate ranges from history, retrospective actions |
| Review | [Review](review/reference.md) | Cost of late defects, review evidence, approval by change type, review as a gate not a ceremony |
| Release | [Release](release/reference.md) | Pre-release checks, small batches and observation windows, rollback cost, release records |

## Scope

- Rules state what must be done; this layer gives the rationale, the comparison, and the sources.
- Cite a source here instead of arguing from taste; a review comment gains weight when it can point at the cost table.

## Sources

- Kanban, WIP limits, and batch validation as practised in small repositories
- Weinberg on context switching, for why one batch beats many interruptions
- MoSCoW and WSJF, for coarse priority levels
- Amdahl and Brooks, for why parallelism has a ceiling once a shared contract is touched
