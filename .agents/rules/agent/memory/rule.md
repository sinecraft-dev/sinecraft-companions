# rule

Knowledge base: [reference.md](../../../references/agent/memory/reference.md)

## Scope

Persistent notes, council records, session state, and optional host-provided memory.

## Sources

- Rules own requirements; project files own current implementation facts.
- A council record owns its proposal, membership, ballots, decision, dissent, and supersession history.
- A note records context, consequences, and validation of one decision; link the council record instead of copying its votes.
- A task queue owns work status. Session state is scratch tracking, not proof of an implemented change.
- Host memory is an optional retrieval index of cited durable facts, never the authority for a decision or requirement.

## Promotion and retrieval

- Store only verified, durable, actionable facts with a source path and scope.
- Do not promote proposals, unresolved votes, temporary tool availability, test results, or task status into memory.
- Do not store secrets, personal data, or sensitive council material in host memory.
- Check for duplicates before storage. Correct or invalidate stale entries through the host's supported mechanism; never claim deletion that did not occur.
- Re-read the cited source before acting when a remembered fact conflicts with current files or a new instruction.
- Repository facts stay repository-scoped. Changing shared user-level preferences or installations requires explicit cross-repository authorization.
- When no memory facility exists, use source links and repository indexes; no new memory service or duplicate fact store is required.

## Decision lifecycle

- A decided route does not mean implementation exists. Keep the implementation task and note state separate from the council outcome.
- Preserve superseded decisions and their links. Do not overwrite history to make an earlier judgment look current.
- Update a binding rule explicitly when a decision changes it; a note or a vote alone does not silently rewrite the rule.

Skill: [agent](../../../skills/agent/SKILL.md). Category: [rule.md](../rule.md).
