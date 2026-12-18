# reference

Rule: [rule.md](../../../rules/agent/memory/rule.md)

## Core concepts

| Artifact | Question answered | Lifecycle |
| ---- | ---- | ---- |
| Rule | What is required now? | Explicitly revised under review |
| Knowledge file | Which concept or external evidence is relevant? | Small, selectively retrieved topics |
| Council record | Who evaluated which routes, and what was decided? | Proposed, voting, decided, blocked, superseded |
| Note | Why was the decision made and what happened after implementation? | Proposed, implemented, rejected, archived |
| Task queue | What work remains? | Open through committed acceptance |
| Host memory | Where is a durable fact worth retrieving? | Derived, optional, invalidated when its source changes |

The distinction follows the repository's [note lifecycle](../../../notes/note.md) and [council protocol](../../../rules/workflow/council/rule.md). Notes are organizational memory in the broad sense, but are not the same facility as an agent host's memory store.

## Common pitfalls

- Recalling a proposal as a binding decision bypasses review.
- Copying a ballot tally into a note and a memory creates competing records.
- Persisting every observation increases retrieval noise rather than useful context.
