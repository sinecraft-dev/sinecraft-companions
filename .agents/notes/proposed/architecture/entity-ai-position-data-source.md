# World Memory as the source of history paths

## Context

The owner wants an entity to follow the trail of another entity, for example a tamed wolf that follows the trail of its owner. A replay file is a raw network packet stream organized by millisecond time stamps, and it holds more than a decision needs. The question came with task row T-005 and the [design record](../../../../docs/design/entity-ai-goal-plan-memory.md).

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| A shared, neutral World Memory that keeps bounded history paths and answers read-only queries | One source for every entity, few device resources, and no replay code in the project | One service to define, and a dependency on a provider of the raw positions |
| Build a full replay mod in the project | Full control over the raw data | A second implementation of event collection, timeline storage, and replay rendering |
| Let each entity keep the paths of other entities in its own `EntityMemory` | No new service | A copy of the same path in every entity, a private memory that grows, and paths that are lost with the entity |

## Decision

World Memory will be a shared, neutral world memory service that acts like an MCP service. It is independent of `EntityMemory`. Its default scope is one bounded history path for each collected entity, and the scent trail strength derived from that path. Every record has a bounded capacity, becomes invalid with time, and leaves by eviction of the oldest record, so World Memory stores nothing for the long term. Only the collection and the invalidation cleanup of World Memory write or evict a record. Every entity queries by position. A query by entity for the complete path exists at the low level, and a Goal receives a path only through the Olfactory Sniff. The project will not build a full replay mod. By default an existing replay mod that exposes a read-only path query provides the positions. Only when no mod provides the necessary data, or does not meet a constraint, will the project evaluate a minimal dedicated provider. Binding constraints live in the [project rule](../../../rules/project/sinecraft-companions/rule.md).

## Consequences

- World Memory keeps no full event stream, no semantic vector, and no visual trace.
- Vibration events stay with the vanilla sensors and the vanilla vibration system.
- Terrain change summaries and container change records are optional and stay open in C-006.
- The scent formula, the stack limits, and the Olfactory Sniff range stay open in C-004, C-005, and C-007.
- The concrete implementation is not selected by this decision. The selection enters the task board as its own row.

## Validation

The unit tests listed in the design record prove the bounded stack, the time invalidation, and the separation of one path per entity. A manual run with the selected provider proves that a tamed wolf follows the trail of its owner through the Olfactory Sniff.
