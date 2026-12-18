# EntityAI World Memory storage structure

## Context

World Memory keeps history trails for every collected entity, and its storage layout decides resource use and query cost. A design session fixed the records, their eviction, and the index layout. The role decision is in [World Memory as the source of history paths](entity-ai-position-data-source.md); the detailed design is in the [design record](../../../../docs/design/entity-ai-goal-plan-memory.md) delivered by task row T-005.

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| One bounded stack per entity, newest on top, with a chunk index as a query container only | Bounded memory, newest-first reads, position lookup, no long-term record | Two indexes to maintain, and per-entity trails separate from the chunk index |
| A full event stream or timeline store | Complete history | Unbounded storage that duplicates a replay mod |
| A semantic vector store | Similarity queries | Cost and structure that path trails do not need |
| A first-in first-out queue per entity | Familiar queue operations | Read order and eviction semantics do not match newest-first trail queries |

## Decision

World Memory keeps one bounded history path per collected entity as a stack: new nodes are pushed on top, a read walks newest first, a push on a full stack evicts the oldest node, a node outside the time window becomes invalid, and the whole stack is deleted when the entity dies or vanishes. A chunk is only an index and a query container; trails stay organized by entity, and the storage is not a vector store and holds no full event stream. Only the collection of World Memory pushes a node and only its invalidation cleanup removes one; no entity modifies a record. The default scope is the bounded entity history path and the scent trail strength derived from it; sounds, particles, player state, terrain detail, and the full packet stream are excluded, and key terrain and container records stay optional under C-006. Binding constraints live in the [project rule](../../../rules/project/sinecraft-companions/rule.md).

## Consequences

- Storage size is bounded by collected entities multiplied by the capacity of one path.
- A goal reads only valid trail nodes through the Olfactory Sniff; a complete path by entity id stays at the low level.
- The capacity, time window, and sampling interval stay open in C-005, and the scent formula and decay rate in C-004 of [CONFIRM.md](../../../../CONFIRM.md).

## Validation

The unit tests under `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/worldmemory` cover recording, expiry, bounded eviction, the sniff gate, and entity removal; the storage sketch in the [detailed design](../../../../docs/design/entity-ai-goal-plan-memory.md) is reviewed against those tests.
