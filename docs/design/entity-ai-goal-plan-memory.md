# EntityAI goal, plan, memory, World Memory, and orchestration driver detailed design

English | [中文](entity-ai-goal-plan-memory.zh.md)

Status: draft | Owner: project owner | Last reviewed: 2026-12-18
Review trigger: when an implementation unit lands or the owner answers C-001 to C-007.

## Context and links

- Context: The EntityAI framework (`sinecraft-entity-ai`) has a working goal, plan, memory, decision, and orchestration core, and the owner has confirmed how goal, plan, priority, sub-goals, memory storage, World Memory, and orchestration drivers relate. This document records that design before any code changes.
- Requirement: [task row T-005](../../.agents/queue/task.md)
- Outline design: [layered entity AI mechanism](../implementation-checklist.md), section 2.4 of the implementation checklist. `docs/architecture.md` does not exist yet.
- Page specification: none: no page changes

## Goals and non-goals

Goals:

- Fix the ownership of priority: it is an attribute of a goal, and a plan reads it.
- Define the relation between the one active goal, its plan, and sub-goals.
- Define the promotion path from short-term perception to mid-term state and to long-term goals, and the goal life cycle.
- Define the storage boundary between runtime memory and the world save, including goal persistence and restore conditions.
- Define World Memory as a shared, neutral world memory service, with its collection scope, stored fields, structure, and access rules.
- Define one orchestration driver seam with a model driver and a code or script driver that share the same rules.
- Separate what the code implements today from what this design adds.

Non-goals:

- The trigger conditions for the EMERGENCY and LOCKED levels: [C-001](../../CONFIRM.md) and [C-002](../../CONFIRM.md) are open.
- The language and format of the scripts for the code or script driver.
- The open items of the implementation checklist, section 7, including the registration naming of vanilla capabilities. This document does not close them.
- Gameplay goals of the golems mod.
- The shared world-level data of World Memory: its own service owns it. EntityAI only queries it.
- The capacity of one history path stack, its time window, and its sampling interval: [C-005](../../CONFIRM.md) is open.
- The rule for key terrain changes, and whether container changes are recorded: [C-006](../../CONFIRM.md) is open.
- The parameters of the Olfactory Sniff query range: [C-007](../../CONFIRM.md) is open.

## Terms

| English | 中文 | Meaning in this document |
| ---- | ---- | ---- |
| Goal | 目标 | What an entity wants to achieve, with its target, parameters, completion condition, and priority |
| Plan | 计划 | How to reach one goal next: ordered capability calls and sub-goals |
| Sub-goal | 子目标 | A goal that exists only inside the plan of its parent goal |
| Priority | 优先级 | The preemption level of a goal: NORMAL, LOCKED, or EMERGENCY |
| Decision engine | 决策器 | The code that selects a goal and its level from knowledge, memory, and perception |
| Orchestrator | 编排器 | The component that builds, maintains, and adjusts plans and executes their steps |
| Driver | 驱动器 | The part that produces plans for the orchestrator: a model or code |
| Short-term perception | 短期感知 | Temporary sensing data with a time to live |
| Mid-term state | 中期状态 | Current physical and mental values and relation pairs |
| Long-term goal | 长期目标 | A goal that stays valid across sessions until it ends |
| Knowledge | 知识 | Structured rules and lists: food ids, default relations, thresholds |
| Runtime memory | 运行时内存 | The memory of the running game process |
| World save | 世界存档 | The persistent data of a Minecraft world |
| World Memory | 世界记忆 | A shared, neutral world memory service that keeps bounded history paths and answers read-only queries |
| Olfactory Sniff | 嗅探 | The query of the olfactory channel over the position trails in World Memory |

## Current implementation and design extensions

Paths in this section are relative to `mods/entity-ai/src/main/java/dev/sinecraft/companions/entityai/`.

| Area | Implemented today | This design adds |
| ---- | ---- | ---- |
| Memory (`memory/EntityMemory.java`) | An in-memory store: percepts with a time to live (default cap 64), relation pairs (default cap 32), goals without a cap, one active goal id, physical and mental state, and a ring of action outcomes (default cap 16). No persistence. | A storage boundary, a world-save snapshot, a retention rule for goals, and a restore filter. |
| Goal (`memory/Goal.java`) | Fields for id, type, target, value, priority, creation tick, and expiry tick. | A `persistence` attribute that separates long-term goals from session goals such as escape. |
| Plan (`orchestration/Plan.java`) | A flat list of capability steps for one goal, with a step index and a status. The plan receives a priority as a constructor argument. | Sub-goals inside a plan, and the rule that a plan reads the priority of its goal and owns no copy. |
| Priority (`orchestration/Priority.java`, `PriorityArbiter.java`) | Levels NORMAL, LOCKED, and EMERGENCY. LOCKED preempts NORMAL, and only EMERGENCY preempts LOCKED. | No change to the preemption matrix. The conditions that produce LOCKED and a low-health EMERGENCY stay open. |
| Decision (`decision/DecisionEngine.java`) | A pure-code engine: hard suppression, an EMERGENCY escape goal when danger exceeds the tolerated limit, and a lexicographic ranking that never sums factors. It returns a decision and does not write memory. | No change. |
| Orchestration (`orchestration/Orchestrator.java`) | One active plan and one paused plan, sandbox validation before each step, a safety interrupt that pauses the plan, and a resume at the saved step. | A driver seam: plan generation, maintenance, and adjustment move behind one interface with two drivers. |
| Model loop (`loop/MinimalAgentLoop.java`, `model/`) | A model client and a minimal agent loop that choose among allowed capabilities. | Named as the model driver. The code or script driver is future work. |
| World Memory | No code. | A new service outside `EntityMemory`, with the scope, fields, structure, and access rules of this document. |

## Goal, plan, and priority

### Ownership of priority

- Priority is an attribute of a Goal. A Plan has no priority of its own.
- A plan reads the priority of its goal for every preemption check, so a change of the goal level applies to the running plan without a second copy.
- `PriorityArbiter.canPreempt(candidate, current)` keeps its matrix: NORMAL is preempted by LOCKED and EMERGENCY, LOCKED is preempted by EMERGENCY only, and EMERGENCY is preempted by nothing.

### One active goal and its sub-goals

- An entity has one active goal at a time and one plan that executes it.
- Candidate goals that are not active stay in memory. The decision engine decides whether one of them replaces the active goal.
- A Goal answers what to achieve. A Plan answers how to reach it next. A capability answers what can be used.
- A plan step is either a capability call or a sub-goal. A sub-goal has its own plan.
- A sub-goal belongs to the plan of its parent goal. It is not a long-term goal, the memory does not store it as one, and the world save never contains it.
- The orchestrator creates, maintains, and adjusts sub-goals. It does not change long-term memory or the parent goal.
- When a sub-goal completes or becomes invalid, the result returns to the parent goal. The orchestrator combines the sub-goal results to decide whether the parent goal is reached.

The table shows the parts of one goal.

| Part | Content | Owner |
| ---- | ---- | ---- |
| Goal | Keep a distance of at least N blocks from entity E, with a priority | Decision engine |
| Plan | Compute the escape direction, choose the movement mode, choose the path strategy, check the distance each tick | Orchestrator through its driver |
| Capabilities | Vanilla escape behaviour, movement, pathfinding | Capability layer |

### Goal life cycle

| Event | Detected by | Effect on the goal | Effect on the plan |
| ---- | ---- | ---- | ---- |
| The decision engine selects a goal | Decision engine | The goal becomes active | The orchestrator builds a plan |
| The completion condition holds | Orchestrator on its per-tick check, or a tool result | The goal completes | The plan completes |
| The target vanishes | Sensor or tool result, handed to the decision engine | The goal ends as vanished | The plan is cancelled |
| The goal is infeasible, for example an unreachable path or a rejected capability | Sandbox or tool result, handed to the decision engine | The goal ends as infeasible | The plan fails |
| A goal at a higher level preempts | Decision engine and `PriorityArbiter` | The higher goal becomes active | The lower plan pauses and stays resumable |

- The main loop runs until the entity is destroyed. The end of a goal ends its plan and never stops the loop.

## Memory tiers and storage boundary

| Tier | Content | Lives in | Written to the world save | Refresh and eviction |
| ---- | ---- | ---- | ---- | ---- |
| Short-term perception | Percepts: entity id, type, and position, the block underfoot, message ids with a time to live. Action outcomes also stay here. | Runtime memory only, where sensing leaves them | Never. After a restart the sensors collect percepts again on every tick, which is the cost sensing has in every session | Refreshed by sensing on every tick, removed at the end of its time to live, deduplicated by id, oldest entry evicted at the cap (64 percepts, 16 outcomes) |
| Mid-term state | Physical state, mental state, and relation pairs | Runtime memory | Not by default. The optional cache is open in [C-003](../../CONFIRM.md). | Updated by each state change, refreshed or evicted by its validity period and invalidation conditions, oldest relation evicted at the cap (32) |
| Long-term goals | Goals with `persistence` set to `world` | Runtime memory as the main path | Yes, as a snapshot at a save checkpoint when the retention rule holds | No cap. A goal leaves memory only when it ends |
| Confirmed knowledge | Structured entries promoted from memory after repeated validation and confirmation by the owner, with source and version | Runtime memory, loaded from the mod configuration | Yes, with the same snapshot | Replaced when the knowledge version changes |

World Memory is not a row of this table. It is not memory of the entity and is not part of `EntityMemory`. The [World Memory](#world-memory) section defines it.

### Promotion

- A percept is temporary sensing data. The memory system writes it to mid-term state or to a long-term goal only after the decision engine screens it and the orchestrator confirms the related outcome.
- A tool returns raw results, such as a broken block or an unreachable path. The decision engine verifies the result and hands the change to the memory system, which performs the write. Behaviour and orchestration do not write memory.
- An entry becomes structured knowledge only after repeated validation and confirmation by the owner. The entry keeps its source and version.

### Runtime memory and save checkpoints

- During play, goals and mid-term state are read and written in runtime memory at tick rate and change with the state of the entity.
- The framework writes no save data on a tick.
- The loader adapter calls one framework save hook when the world save writes its data: at an autosave or when the world closes. The framework never calls the hook on its own schedule.
- The hook writes a snapshot of the goals that pass the retention rule and of the confirmed knowledge. A per-entity dirty flag skips entities whose goals and knowledge did not change since the last snapshot.
- The framework defines a loader-neutral snapshot store contract in pure Java. Each loader adapter binds the contract to the persistent data of the world. The framework writes no plain external files.

## World Memory

### Role and boundary

| Kind | Scope | Content | Who may write |
| ---- | ---- | ---- | ---- |
| `EntityMemory` | One entity | Short-term perception, mid-term state, and long-term goals | The memory system of that entity |
| World Memory | The world, for the entities it collects | Bounded history paths with timestamps and expiry, and the scent trail strength derived from them | World Memory itself, through its own collection and invalidation mechanisms only |
| Full replay | The whole world | All world events, a timeline store, and replay rendering | A replay mod. EntityAI does not build it |

- World Memory is the formal name of the capability. Its role and interface are a historical path storage, also called a path history provider. It is not named replay.
- World Memory is an objective and neutral world memory service. It is independent of `EntityMemory` and acts like an MCP service or a shared knowledge base.
- World Memory is not the private memory of one entity and is not a full replay. It makes no decision, defines no Goal, and changes no world state.
- Every entity may query World Memory through its query interface. No entity may modify a record. Only the collection and the invalidation cleanup of World Memory itself write or evict a record.
- On a query, World Memory returns only a bounded trail whose validity it has checked. A node outside the time window and a node of an entity that is gone are not returned.
- Goals, plans, and priority preemption stay in the decision engine and the orchestrator of EntityAI. World Memory supplies perception input only, at the same position as a sensor result.
- Direction: the project does not build a full replay mod. Existing replay mods already cover the collection of all world events, timeline storage, and replay rendering. EntityAI needs the history of positions, not a full recording and replay.
- By default the implementation behind World Memory is an existing replay mod that exposes a read-only path query. EntityAI takes over no storage and implements no replay.
- Only when no existing mod provides the necessary data, or when a mod does not meet a constraint such as the namespace or the cleanup on entity death, does the project evaluate a minimal dedicated path history provider. A second full replay mod is ruled out.
- This document does not select the concrete implementation.

### Collection scope

The default scope of World Memory has two records: the bounded history path of an entity, and the scent trail strength derived from that path. Every other record is optional. It enters World Memory only when the owner confirms it in its own row.

| Object | What World Memory collects | Status |
| ---- | ---- | ---- |
| Entities and players | One bounded history path for each collected entity | Decided: the coverage is global |
| The position of an entity | A path node at each sample | Decided. The sampling interval is open: [C-005](../../CONFIRM.md) |
| A history path | The scent trail strength derived from the path, and its decay | The owner is decided. The formula and the decay rate are open: [C-004](../../CONFIRM.md) |
| A summary of a key terrain change | A structured summary of the change | Optional, not in the default scope. Pending: [C-006](../../CONFIRM.md) |
| An important container change | A structured record of the change | Optional, not in the default scope. Pending: [C-006](../../CONFIRM.md) |
| The death or vanishment of an entity | No data. The event deletes the whole history path of that entity | Decided |
| Sounds, particles, chunk details, and other world events | Nothing | Decided: excluded by default |
| A full replay of the world | Nothing. A replay mod owns it | Decided |

### Lean collection against a full replay

A replay file is a raw network packet stream organized by millisecond time stamps, not a list of structured events. Public descriptions summarize its content as player state, entity positions with animations, and block and chunk data. World Memory takes these raw categories only as a reference. From them it filters the structured conclusions that have value, and it stores no packet stream.

Hard constraints of World Memory:

- Every history path has a bounded capacity.
- Every node becomes invalid with time.
- A push on a full stack evicts the oldest node.
- World Memory stores nothing for the long term. Every record leaves by eviction or by deletion, so no record stays resident without a limit.
- World Memory occupies few device resources. It has no full event stream and no storage that grows without a limit. The size is bounded by the number of collected entities multiplied by the capacity of one history path.

| Raw category in a replay | Structured conclusion that World Memory may keep | Status | Keep or evict | Resource control |
| ---- | ---- | ---- | ---- | ---- |
| Entity positions and animations | The lean history path of an entity: path nodes with a position and a time | Decided | Evicts the oldest node at the capacity and a node outside the time window. Deletes the whole stack when the entity dies or vanishes | One bounded stack per entity. The capacity is open: [C-005](../../CONFIRM.md) |
| Entity positions and animations | The scent trail strength derived from a history path, and its decay | The owner is decided. The formula and the decay rate are open: [C-004](../../CONFIRM.md) | Follows the history path | One value per history path |
| Block and chunk data | A summary of a key terrain change | Optional, not in the default scope: [C-006](../../CONFIRM.md) | If adopted: evicts a record outside its time window and the oldest record at the count limit | If adopted: a bounded count of records |
| Player state | Nothing | Decided: not collected | Stores nothing | No storage |
| Sounds, particles, and chunk details | Nothing | Decided: excluded by default | Stores nothing | No storage |
| The full packet stream | Nothing | Decided: left to the replay | Stores nothing | No storage |
| Any other raw category | Nothing, unless the owner adds it in a later row | Decided: excluded by default | Stores nothing | No storage |

### Recommended records

The table lists the records that have value for a decision, with the smallest set of fields. The first two records form the default scope. The other two are optional and are collected only when the owner confirms them. A record that is not in the table is not collected.

| Record | Why it has value | Minimal fields | Division of work with `EntityMemory` | Keep or evict | Status |
| ---- | ---- | ---- | ---- | ---- | ---- |
| Entity history path | A reader can follow where an entity was | Entity id, entity type, time, entity position, block position, sampling validity | World Memory keeps the fact about the world. `EntityMemory` keeps only a goal or a perception cue that refers to the path | Bounded capacity, time window, oldest-node eviction, and deletion of the stack on death or vanishment | Decided: default scope |
| Scent trail strength | It turns a path into a cue once, instead of a separate computation in every entity | Strength, decay, time of the last update | World Memory keeps the value. Each entity reads it and decides on its own | Follows the history path | Decided as part of the default scope. The formula and the decay rate are open: [C-004](../../CONFIRM.md) |
| Key terrain change summary | An entity learns that a route, a resource, or a danger changed without sensing the place again | Region position, change kind, block before, block after, time | World Memory keeps the summary. `EntityMemory` keeps the goal that uses it | A bounded count, time invalidation, and oldest-record eviction | Optional, not in the default scope: [C-006](../../CONFIRM.md) |
| Important container change | An entity learns that a container it relies on changed | Position, time, change kind | World Memory keeps the change. `EntityMemory` keeps the goal that uses it | A bounded count, time invalidation, and oldest-record eviction | Optional, not in the default scope: [C-006](../../CONFIRM.md) |

Items that stay with the owner:

- The formula and the decay rate of the scent trail strength: [C-004](../../CONFIRM.md).
- The capacity, the time window, and the sampling interval of a history path: [C-005](../../CONFIRM.md).
- Which terrain changes count as key, whether important container changes are recorded, and the count limit and time window of these records: [C-006](../../CONFIRM.md).
- Any further record, for example item drops: it enters World Memory only through a new row that the owner requests.

### Key terrain changes

- This section is optional. It applies only when [C-006](../../CONFIRM.md) adopts terrain summaries. The default scope does not contain them.
- World Memory stores only a summary of a key terrain change. A key change affects navigation, resource use, or danger assessment.
- World Memory stores no full block update. Ordinary terrain detail stays with the replay.
- A terrain change that an entity senses itself is a percept of that entity and stays in `EntityMemory`. World Memory holds only the shared summary.

| Item | Rule | Status |
| ---- | ---- | ---- |
| Scope | Only summaries of key terrain changes. No full block updates | Optional: the owner decides in [C-006](../../CONFIRM.md) whether the record exists |
| Inclusion | A change enters only when it affects navigation, resource use, or danger assessment, and when it matches the rule for key changes | The three effects are decided. The rule for key changes is open: [C-006](../../CONFIRM.md) |
| Minimal fields | Region position, change kind (navigation, resource, or danger), block before, block after, time | Proposed in this document |
| Eviction | A bounded count, time invalidation, and eviction of the oldest record | The mechanism is decided. The values are open: [C-006](../../CONFIRM.md) |
| Query | A read-only query by region or by change kind. It returns only valid summaries | Proposed in this document |
| Use in EntityAI | EntityAI turns a summary into a perception cue. The goal that uses the cue stays in `EntityMemory` | Proposed in this document |

### Olfactory Sniff

- An entity does not read a visual image. The olfactory channel reads the history path of a target and the scent trail derived from it: strength, direction, and decay.
- Vanilla Minecraft has two different channels on the Warden. Vibration is produced by world events, such as movement, a thrown item, or an interaction. Smell is a periodic sniff that follows a position trail and raises the suspicion state even when the target is silent.
- `WardenGoal` starts a sniff on a cycle. The Bedrock `behavior.sniff` sets a sniff radius, a cooldown, a duration, and a suspicion state.
- EntityAI keeps the two channels apart. Vibration events go through the vanilla sensors and the vanilla vibration system. World Memory stores no vibration event and provides only the history path and the decay of the scent trail.
- The Warden is a reference. The design does not state that every vanilla mob can smell.
- EntityAI names its olfactory sensor the Olfactory Sniff (嗅探) and models it on the Warden sniff. The trigger condition, the detection range, the cooldown, and the update of the target state follow the Warden pattern. The values come from the species template, and only a species whose template grants the olfactory channel has the sensor.
- The Olfactory Sniff is extended to read the path stack of World Memory. It samples by channel, queries the paths in its range, groups the nodes by entity id, and joins them into the path of each candidate entity. It reads the freshness of a path from its newest node.
- The Olfactory Sniff raises the suspicion state of a target from the position trail, also when the target is silent.
- Vision stays with the sensor of each entity. World Memory stores no visual trace.

### Stored fields

| Field | Content | Status |
| ---- | ---- | ---- |
| Entity id | The id of the entity that moved | Decided |
| Entity type | The type of the entity | Decided |
| Time | A time stamp or a relative time stamp | Decided. The implementation chooses one form |
| Entity position | The exact position of the entity | Decided |
| Block position | The block position that corresponds to the entity position | Decided |
| Sampling validity | Whether the sample is valid | Decided |
| Scent trail strength and decay | The decay strength kept with each node | Open: formula and decay rate in [C-004](../../CONFIRM.md) |
| Sampling source | Which collection produced the node | Decided |
| Terrain change summary | Region position, change kind, block before, block after, time | Optional: the fields exist only if [C-006](../../CONFIRM.md) adopts terrain summaries |
| Container change record | Position, time, change kind | Open: the fields exist only if [C-006](../../CONFIRM.md) adopts container changes |

### Stack structure and access

- The path nodes of one entity form one bounded stack. The capacity of the stack is the maximum number of nodes that one history path keeps. The value is not set: [C-005](../../CONFIRM.md).
- A new node is pushed on the top of the stack.
- A read walks from the top to the bottom, so the newest node comes first and older nodes follow.
- When the stack is full, a push evicts the oldest node at the bottom. The stack is not a first-in first-out queue.
- A node becomes invalid when it leaves the time window of the history path. The length of the window is not set: [C-005](../../CONFIRM.md).
- Only the collection of World Memory pushes a node. Only its invalidation cleanup removes an invalid node, and it deletes the whole stack of an entity when that entity dies or vanishes.
- Every entity reads through the query interface and writes nothing.

Storage structure:

- World Memory is not a vector store. It keeps one bounded position trail for each entity.
- A chunk is only an index and a query container. The trails stay organized by entity.
- One position can link to different passing entities at different time stamps. One time stamp can record several entities that pass the same position.
- World Memory stores no full event stream and no semantic vector in this structure.

### Storage structure in code

The code is a design sketch with Yarn names. It changes no project source. Every limit stays configurable, and no value is decided.

```java
/** Design sketch only: no project source is changed by this document. */
public enum SampleSource { MOVEMENT, TELEPORT, VEHICLE }

/** One node of a history path. */
public record PathNode(
        UUID entityId,
        EntityType<?> entityType,
        Vec3d entityPos,
        BlockPos blockPos,
        long tick,
        SampleSource source,
        double decay) {

    /** The node is valid while it stays inside the time window. */
    boolean isValid(long nowTick, long windowTicks) {
        return nowTick - tick <= windowTicks;
    }
}

/** One bounded stack per entity: the newest node is on top, the oldest at the bottom. */
public final class PathStack {
    private final ArrayDeque<PathNode> stack = new ArrayDeque<>();
    private final int capacity;

    PathStack(int capacity) {
        this.capacity = capacity;
    }

    /** Only the collection of World Memory calls this method. */
    void push(PathNode node) {
        stack.addFirst(node);
        while (stack.size() > capacity) {
            stack.removeLast();
        }
    }

    /** Only the invalidation cleanup of World Memory calls this method. */
    void evictExpired(long nowTick, long windowTicks) {
        stack.removeIf(node -> !node.isValid(nowTick, windowTicks));
    }

    /** A read walks from the top to the bottom, so the newest node comes first. */
    List<PathNode> newestFirst() {
        return List.copyOf(stack);
    }
}

/** The storage of World Memory. It is not a vector store. */
public final class WorldMemoryStore {
    /** Entity index: one ordered path for each entity. */
    private final Map<UUID, PathStack> byEntity = new HashMap<>();
    /** Chunk index: the nodes of one chunk. A chunk is only a query container. */
    private final Map<ChunkPos, List<PathNode>> byChunk = new HashMap<>();

    /** Low level: the complete valid path of one entity. A Goal does not call it by default. */
    List<PathNode> pathOf(UUID entityId, long nowTick, long windowTicks) {
        PathStack path = byEntity.get(entityId);
        return path == null ? List.of()
                : path.newestFirst().stream()
                        .filter(node -> node.isValid(nowTick, windowTicks))
                        .toList();
    }

    /** Upper level: the valid nodes of a box. The Olfactory Sniff uses this query only. */
    List<PathNode> nodesIn(BlockPos min, BlockPos max, long nowTick, long windowTicks) {
        List<PathNode> result = new ArrayList<>();
        for (List<PathNode> nodes : byChunk.values()) {
            for (PathNode node : nodes) {
                if (inBox(node.blockPos(), min, max) && node.isValid(nowTick, windowTicks)) {
                    result.add(node);
                }
            }
        }
        return result;
    }
}
```

```java
/** The parameters of a sniff. Every value is configurable, and no value is decided. */
public record SniffRange(
        int candidateRegion,
        int subRange,
        long windowTicks,
        int capacity,
        Set<EntityType<?>> entityTypes) {
}

/** Low level: World Memory itself, and framework code that the owner authorizes. */
public interface WorldMemoryLowLevel {
    List<PathNode> pathOf(UUID entityId);

    List<PathNode> nodesIn(BlockPos min, BlockPos max);
}

/** Upper level, the default: the only interface that serves the olfactory capability. */
public interface WorldMemorySniffApi {
    /** A query by position. The interface has no write operation and no query by entity id. */
    List<PathNode> sniff(BlockPos center, SniffRange range);
}
```

```java
/** One candidate that the olfactory capability returns. */
public record Candidate(UUID entityId, Vec3d latestPos, double freshness) {
}

/** The olfactory capability of EntityAI. It separates one path for each entity. */
public final class OlfactorySniff {
    private final WorldMemorySniffApi worldMemory;

    List<Candidate> sniff(BlockPos center, SniffRange range, long nowTick) {
        Map<UUID, List<PathNode>> nodesByEntity = new LinkedHashMap<>();
        for (PathNode node : worldMemory.sniff(center, range)) {
            if (range.entityTypes().contains(node.entityType())) {
                nodesByEntity.computeIfAbsent(node.entityId(), id -> new ArrayList<>()).add(node);
            }
        }
        List<Candidate> result = new ArrayList<>();
        for (Map.Entry<UUID, List<PathNode>> entry : nodesByEntity.entrySet()) {
            List<PathNode> path = entry.getValue().stream()
                    .distinct()
                    .sorted(Comparator.comparingLong(PathNode::tick).reversed())
                    .toList();
            result.add(new Candidate(entry.getKey(), path.get(0).entityPos(), freshness(path, nowTick)));
        }
        return result;
    }

    double freshness(List<PathNode> path, long nowTick) {
        throw new UnsupportedOperationException("formula not decided: C-004");
    }
}
```

- `PathNode` holds the entity id, the entity type, the entity position, the block position, the tick, the sampling source, and the decay.
- `PathStack` is the bounded stack: a push on a full stack evicts the oldest node, and the cleanup removes a node that left the time window.
- `WorldMemoryStore` keeps two indexes. The entity index maps an entity id to its ordered path. The chunk index maps a chunk to its nodes, so one position can link to many entities and to many time stamps.
- `WorldMemoryLowLevel` supports the query by entity. `WorldMemorySniffApi` is the default for a Goal and for gameplay code, and it has no query by entity id.
- `OlfactorySniff` groups the nodes by entity id, keeps each node once, sorts each path from the newest node, and returns one candidate for each entity. The decision engine and the orchestrator decide whether to follow a candidate.

### Queries

| Query | Input | Result | Who may use it |
| ---- | ---- | ---- | ---- |
| By position | A region, a time window, and an entity type filter | The valid path nodes in the region: entity id, entity type, position, and time stamp | The olfactory capability of EntityAI, which is the Olfactory Sniff |
| By entity | An entity id | The complete valid path of the entity | The low level of World Memory. By default it is not open to a Goal or to gameplay code |

Rules of both queries:

- World Memory returns only nodes that are valid: inside the time window and not evicted.
- World Memory supports both queries. The restriction is on the caller: a Goal and gameplay code do not fetch the complete path of an entity by its id. They receive a path only through the Olfactory Sniff.
- The normal flow has four steps. The Olfactory Sniff queries the blocks or positions in its range. World Memory returns many path nodes with time stamps. The olfactory capability groups the nodes by entity id, separates the path of each entity, and computes the path freshness. It hands the candidate entities to the decision engine and the orchestrator, which decide whether to follow a trail.
- Each entity appears once in a result of the olfactory capability. A node that two sub-ranges of one query return is kept once.
- The path freshness of an entity comes from the time stamp of its newest node. The formula is open: [C-004](../../CONFIRM.md).
- The entity type filter, the time window, and the path stack capacity limit the result before World Memory returns it.

| Access level | Query | Caller | Authorization |
| ---- | ---- | ---- | ---- |
| Low level | By position and by entity | World Memory itself, and framework code that the owner authorizes | A complete path by entity id is supported. A Goal does not use this level to bypass the Olfactory Sniff |
| Upper level, the default | The range sniff, which is a query by position | The olfactory capability, which serves the decision engine and the orchestrator | A Goal and gameplay code receive a path only as the result of the olfactory capability |

### Olfactory Sniff query range

- The Olfactory Sniff (嗅探) is the query of the olfactory channel. It queries the position trails of the many entities that passed a position in a chunk. It is not a vision check and not a vibration check.
- An Olfactory Sniff takes a candidate region and queries the path traces of the entities in it.
- The candidate region is a horizontal range of 256 by 256 blocks, which corresponds to an area of 16 by 16 chunks.
- Inside the candidate region, the Olfactory Sniff queries a sub-range of 16 by 16 by 16 blocks, or a position granularity that the implementation defines.
- The sub-range of 16 by 16 by 16 blocks is a query range. It is not the volume that World Memory stores.
- The range is a configurable parameter. The Olfactory Sniff combines it with the time decay, the path stack capacity, and the entity type filter. It returns candidate entities with their latest position and path freshness.
- The owner proposed these ranges. They are not finally decided: [C-007](../../CONFIRM.md).

### Access from EntityAI

- EntityAI provides no path or event storage capability and implements no replay or screen recording. It has one capability that queries World Memory by position, with read operations only.
- EntityAI keeps locally, outside `EntityMemory`, only the references or structured results of a query that a decision needs. It does not copy the storage and puts no world events into the memory of one entity.
- A local reference that no longer resolves is dropped, and EntityAI queries World Memory again when it needs the data. EntityAI keeps no history path of an entity that is gone.
- Short-term perception, physical and mental state, relation pairs, long-term goals, and plans with sub-goals stay in `EntityMemory` only. World Memory holds none of them.
- A Goal and gameplay code receive the result of the Olfactory Sniff: candidate entities with a separated path and a freshness. By default they do not fetch the complete path of an entity by its id.

### Pending scenario: tracking through path data

- Status: a scenario the owner has not decided on. [C-004](../../CONFIRM.md) holds the question. The scenario is not part of the confirmed design until the owner answers.
- Vanilla Minecraft has a sniff on the Warden only. No vanilla mob follows the trail of another entity by smell. The scenario is one application of the history path data that World Memory provides. A tamed wolf takes an Olfactory Sniff in its range, and the olfactory capability separates the path of its owner from the returned nodes, which resembles tracking by smell.
- EntityAI converts the trail it reads into structured perception cues, such as the direction of the trail. The decision engine uses the cues as perception input.
- EntityAI still records nothing, writes nothing to World Memory, keeps no complete path in the memory of one entity, and puts no other world events into that memory.
- The length of the trail and the sampling granularity are not set.
- The scenario does not change the rules of World Memory: one bounded stack, a push on the top, a read from the top to the bottom, oldest-node eviction, a time window, and the deletion of the stack by World Memory when an entity dies or vanishes.

## Goal persistence and restore

### Snapshot content

The snapshot of one entity contains:

- Long-term goals that pass the retention rule, with their target, parameters, priority, and expiry tick.
- The id of the active goal.
- Confirmed knowledge entries, with source and version.

The snapshot never contains:

- Short-term perception and action outcomes.
- Mid-term state, unless [C-003](../../CONFIRM.md) selects the optional cache.
- Plans, sub-goals, sub-goal progress, and paused plans.
- History paths of World Memory. World Memory owns its own storage.

### Retention at save time

The hook writes a goal only when every condition holds:

1. The `persistence` attribute is `world`. Session goals, including the escape goal, are never written.
2. The goal is not expired at the save tick.
3. The goal is not completed, failed, or cancelled.

### Restore at load time

The framework restores a stored goal only when every condition holds:

1. The goal is not expired at the current tick.
2. The target reference resolves: the target entity exists, or the target position is valid.
3. The knowledge version recorded with the goal matches the loaded knowledge base.

- A goal that fails one condition is not restored. It ends as expired, vanished, or infeasible and does not return as a candidate.
- The framework restores the saved active goal first. The decision engine confirms it against the current perception, and the orchestrator then builds a new plan for it. Emergency preemption applies as in a running session.
- Plans and sub-goal progress are not stored. The orchestrator rebuilds the plan from the restored goal.
- When vanilla Minecraft removes an entity, the framework drops its runtime memory and removes its snapshot entry at the next checkpoint. The framework does not block the removal.

## Orchestration drivers

- The orchestrator has one driver seam. A driver produces, maintains, and adjusts the plan of a goal.
- Two drivers exist behind the seam. The current phase uses the model driver because it is simpler to implement. The code or script driver is future work with a lower runtime overhead.

| Driver | Status | How a plan is produced | Cost |
| ---- | ---- | ---- | ---- |
| Model driver | Current | The model chooses capabilities and parameters from the allowed set, and the framework assembles the plan | One model call per plan request, with its latency and service cost |
| Code or script driver | Future | Plan rules or templates per goal type, written in code or a script | No model call, so a lower runtime overhead |

- Both drivers pass through the same Goal, Plan, priority preemption, completion detection, sandbox validation, and safety policy.
- A switch between the drivers does not change the behaviour semantics of an entity.
- A model never controls the game directly. Its output is a choice among allowed capabilities, and it runs only after parameter validation and the sandbox accept it.

## Interfaces

| Caller | Direction | Contract | Status |
| ---- | ---- | ---- | ---- |
| Decision engine to memory | Outbound call | `MemoryWriter.saveGoal(Goal)`, `setActiveGoal(String)`, and `removeGoal(String)` store the goal that a decision selected | Implemented |
| Orchestrator to memory | Outbound call | `Orchestrator.submit(String goalId, List<PlanStep> steps)` reads the priority through `MemoryView.goal(goalId)` | Proposed: replaces the priority argument of `submit` |
| Driver to orchestrator | Inbound call | The driver returns the steps and sub-goals of a goal as a plan proposal; the orchestrator validates and runs it | Proposed |
| Orchestrator to capabilities | Outbound call | `CapabilitySandbox.validate(capabilityId, arguments)` runs before `Capability.execute(arguments)` | Implemented |
| Orchestrator to listener | Event | `onStepFinished`, `onPlanFinished`, and `onInterrupted` report progress and interrupts | Implemented |
| Loader adapter to framework | Inbound call | A snapshot store contract with `save(entityId, snapshot)` and `load(entityId)`, called at a world save and at entity load | Proposed |
| EntityAI to World Memory | Outbound call | An MCP-style read-only query by position that returns valid path nodes with time stamps. The interface has no write operation. A query for the complete path of one entity exists at the low level only | External dependency: World Memory owns its storage |

## Data

| Data | Stored in | Owner | Migration |
| ---- | ---- | ---- | ---- |
| Percept | Runtime memory, `EntityMemory` | Memory | none |
| Action outcome | Runtime memory, `EntityMemory` | Memory | none |
| Physical and mental state | Runtime memory, `EntityMemory` | Memory | none |
| Relation pair | Runtime memory, `EntityMemory` | Memory | none |
| Goal | Runtime memory, and the world save through the snapshot when `persistence` is `world` | Memory | Additive: a `persistence` component on `Goal`; the escape goal sets `session` |
| Confirmed knowledge entry | Mod configuration, and the world save through the snapshot | Knowledge | Additive: a source and a version on each promoted entry |
| Plan and sub-goal | Runtime memory, `Plan` | Orchestration | none |
| Goal snapshot | World save, through the loader adapter | Memory | New: a snapshot format with a version field |
| History path node | The storage of World Memory | World Memory | none: EntityAI does not write it |
| Local query reference or result | Runtime memory of the reading entity, outside `EntityMemory` | The capability that queries World Memory | none |

## Flows

1. Goal selection: sensing leaves percepts in runtime memory, the decision engine reads knowledge, memory, and perception, and returns a goal with its level.
2. Memory write: the memory system stores the goal and sets it active.
3. Plan creation: the orchestrator asks its driver for a plan, which contains capability steps and sub-goals.
4. Execution: on each tick the orchestrator checks the safety policy, validates the step in the sandbox, runs the step, and reports the result to the listener.
5. Completion: the orchestrator checks the completion condition of the goal and of each sub-goal, and ends the plan when the goal is reached.
6. Save checkpoint: at a world save, the loader adapter calls the save hook, and the hook writes the snapshot of each dirty entity.
7. Restore: at entity load, the loader adapter calls `load`, the framework applies the restore conditions, and the decision engine confirms the restored active goal.

- Exception: the safety policy interrupts a step. The plan pauses with its step index, the decision engine re-evaluates the goal and the level, and the plan resumes at the saved step when the decision engine confirms the goal.
- Exception: a step fails validation or execution. The plan fails, and the decision engine re-evaluates the goal.

## Failure modes

| Condition | Signal | Response | Recovery |
| ---- | ---- | ---- | ---- |
| The snapshot write fails during a world save | The loader adapter reports an exception | The framework logs the failure and keeps the runtime memory, and the world save continues | The next checkpoint writes the snapshot again |
| A snapshot is unreadable or has an unknown version | The parse or version check fails | The framework discards the snapshot and starts with an empty goal set | The owner checks the log; the entity decides from current perception |
| The target of a restored goal is missing | The restore validation fails | The goal is not restored and ends as vanished | The decision engine selects a goal from current perception |
| The model driver fails or times out | `ModelException` | The orchestrator keeps the previous plan or no plan, and the goal stays active | The next decision tick requests a plan again |
| A driver proposes a step outside the allowed capabilities | `ValidationResult` is rejected | The step fails and the plan fails | The decision engine re-evaluates the goal |
| No implementation of World Memory is present | The query capability finds no service | EntityAI runs without history path data | The owner installs an implementation or accepts the degraded behaviour |
| A local reference points to an entity that is gone | The reference does not resolve | EntityAI drops the reference | EntityAI queries World Memory again when it needs the data |

## Test plan

| Level | What it proves | Where |
| ---- | ---- | ---- |
| unit | A plan reads the priority of its goal, and a level change applies to a running plan | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/orchestration/OrchestratorTest.java` |
| unit | Sub-goal results aggregate to the parent goal | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/orchestration/OrchestratorTest.java` |
| unit | The retention rule writes long-term goals and skips expired, completed, and session goals | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/memory/EntityMemoryTest.java` |
| unit | The restore filter rejects expired goals and goals with a missing target | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/memory/MemorySnapshotTest.java` (proposed) |
| unit | An invalid local reference is dropped, and a new query returns a valid history path | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/framework/FrameworkIntegrationTest.java` |
| integration | Decision, memory, and orchestration agree on one goal life cycle | `mods/entity-ai/src/test/java/dev/sinecraft/companions/entityai/framework/FrameworkIntegrationTest.java` |
| manual | A long-term goal continues after a restart, and an escape goal does not return | Start a headless dev server, let an entity hold a long-term goal, run `save-all`, stop and restart the server, and observe the entity |

## Open questions

| Question | Needs answer from | Blocks |
| ---- | ---- | ---- |
| C-001: the conditions that raise a goal to EMERGENCY beyond danger above the tolerated limit | Project owner | The EMERGENCY trigger implementation |
| C-002: the conditions that raise a goal to LOCKED | Project owner | The LOCKED trigger implementation |
| C-003: whether mid-term state is cached to the world save as an optional startup cache | Project owner | The final memory store contract and the save and restore unit |
| C-004: whether tracking through path data is adopted, and the formula and decay rate of the scent trail strength | Project owner | The perception cues of the scenario |
| C-005: the capacity of one history path stack, its time window, and its sampling interval | Project owner | The limits of World Memory |
| C-006: which terrain changes count as key, whether container changes are recorded, and the count limit and time window of these records | Project owner | The terrain and container records of World Memory |
| C-007: the parameters of the Olfactory Sniff query range | Project owner | The range of the olfactory channel |

The open questions are in the [confirmation queue](../../CONFIRM.md).

## Delivery

| Unit | Queue row | Paths |
| ---- | ---- | ---- |
| This design record | T-005 | `docs/design/entity-ai-goal-plan-memory.md`, `docs/design/entity-ai-goal-plan-memory.zh.md` |

The implementation units of this design are not queued. Each unit enters the task board as its own row when the owner asks for implementation.

## Decisions

- [EntityAI goal priority ownership](../../.agents/notes/proposed/architecture/entity-ai-goal-priority.md)
- [EntityAI active goal and sub-goal plan](../../.agents/notes/proposed/architecture/entity-ai-goal-subgoal-plan.md)
- [EntityAI memory promotion](../../.agents/notes/proposed/architecture/entity-ai-memory-promotion.md)
- [Memory storage boundary](../../.agents/notes/proposed/architecture/entity-ai-memory-storage-boundary.md)
- [EntityAI goal persistence snapshot](../../.agents/notes/proposed/architecture/entity-ai-goal-persistence.md)
- [World Memory as the source of history paths](../../.agents/notes/proposed/architecture/entity-ai-position-data-source.md)
- [EntityAI World Memory storage structure](../../.agents/notes/proposed/architecture/entity-ai-world-memory-storage.md)
- [EntityAI olfactory sniff over World Memory](../../.agents/notes/proposed/architecture/entity-ai-olfactory-sniff.md)
- [EntityAI orchestration drivers](../../.agents/notes/proposed/architecture/entity-ai-orchestration-drivers.md)
