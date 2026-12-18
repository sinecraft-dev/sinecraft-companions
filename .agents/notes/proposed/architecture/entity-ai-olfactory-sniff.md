# EntityAI olfactory sniff over World Memory

## Context

World Memory stores bounded history paths, and EntityAI needed one perception channel that reads them without letting a goal fetch a whole path by entity id or mixing in vibration data. A design session fixed the channel and its access path. The decision record is part of the [detailed design](../../../../docs/design/entity-ai-goal-plan-memory.md) delivered by task row T-005.

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| An Olfactory Sniff modelled on the Warden sniff queries World Memory by position and separates trails per entity in the capability | One goal-facing query; vibration stays with vanilla sensors; no whole-path read by entity id | Parameters depend on the species template and two open questions |
| A goal queries the complete path of an entity by id | Direct lookup | Bypasses the access boundary and widens reads for every goal |
| Build an independent vision or raycast tracing sensor | No dependency on history paths | Duplicates world history and cannot read a past trail |

## Decision

EntityAI keeps vibration events with the vanilla sensors and the vanilla vibration system and stores no vibration event in World Memory. It names its olfactory sensor the Olfactory Sniff, models the trigger condition, range, cooldown, and target state update on the Warden sniff, and grants it only to species whose template includes the olfactory channel. The Olfactory Sniff queries World Memory position nodes in its range, groups the nodes by entity id, keeps each node once, sorts each trail newest first, and returns one candidate per entity with its latest position and freshness; the proposed candidate region is 256 by 256 blocks with a 16 by 16 by 16 block sub-range. A goal and gameplay code receive a path only through this capability, never by entity id. Binding constraints live in the [project rule](../../../rules/project/sinecraft-companions/rule.md).

## Consequences

- Vision remains with each entity's own sensor, and World Memory stores no visual trace.
- The Warden is the reference only; the design does not claim every vanilla mob can smell.
- The scent formula and decay rate stay open in C-004, the range parameters in C-007, and the tracking-through-path scenario in both of [CONFIRM.md](../../../../CONFIRM.md).

## Validation

The design test plan commits `FrameworkIntegrationTest` to prove that an invalid local reference is dropped and a new query returns a valid history path, and a manual run with the selected provider proves that a tamed wolf follows its owner's trail through the Olfactory Sniff once C-004 is answered.
