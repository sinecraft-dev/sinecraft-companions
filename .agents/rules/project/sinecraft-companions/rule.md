# rule

Knowledge base: [reference.md](../../../references/project/sinecraft-companions/reference.md)

## Scope

Project-owned requirements for sinecraft-companions: domain concepts, business workflows, data definitions, and constraints that belong to the product rather than to the agent layer.

## Placement

- Keep one `rule.md` per domain topic under this directory.
- Put agent-facing requirements here; leave human-facing narrative, guides, and adoption notes in `docs/`.
- A domain fact that changes behaviour is a rule here; background, sources, and comparisons go to the matching `references/project/sinecraft-companions` page.
- Template mechanics stay in the sibling `path`, `file`, `config`, `ci`, and `unit` topics; do not restate them.
- A domain rule that outgrows one screen splits into a subdirectory with its own `rule.md`.
- A requirement that only lives in `docs/` or only in chat is not binding on an agent; promote it here.

## Submodules

- Manage `autoi18n`, `autoupgrade`, and `conflict-resolution` as git submodules under `mods\autoi18n`, `mods\autoupgrade`, and `mods\conflict-resolution`; each keeps its own GitHub repository, commit history, build, and release workflow.
- Commit and push a change to one of them in its own repository first, then commit the updated submodule pointer in this repository.
- Keep the root Gradle build limited to `entity-ai` and `golems`; a submodule builds with its own Gradle wrapper.
- Keep the submodule path a plain directory name, and keep the repository URL in `.gitmodules` pointing at the `sinecraft-dev` repository.

## Loader boundary

- Treat the deobfuscated Minecraft body as one input per loader: Fabric, Forge, and NeoForge each receive their own body through their own toolchain.
- Do not share, copy, or use as a build input the Minecraft body, its deobfuscated sources, or its caches of one loader for another loader.
- Keep every class that imports a Minecraft, loader, or Mixin type under `mods\<mod>\<loader>-<version>\src`, and keep `mods\<mod>\src` free of such imports so that each loader compiles it against its own body.
- Write and verify the adapter of a loader against the Minecraft body of that loader only. Sources and caches produced by the Fabric toolchain are not a reusable body for Forge or NeoForge, even when the names look identical.
- Look up every Minecraft signature that EntityAI reuses in the body of the target loader, never in the body of another loader.
- Keep the build output of each loader a separate artifact, and copy no compiled class between loader projects.
- A violation is a Minecraft import under `mods\<mod>\src`, a loader project that points at the sources or caches of another loader, or a signature taken from the body of another loader.
- Declare no dependency on the cancelled `companion_core` mod in any loader metadata or build file; a mod declares only the mods it actually uses.
- Use a loader-valid mod id: lowercase ASCII letters, digits, and underscores only, never hyphens, so the NeoForge and Forge metadata validate it; entity-ai uses `sinecraft_entity_ai` and golems uses `companion_golems` on every loader.

## EntityAI framework

Design: [detailed design](../../../../docs/design/entity-ai-goal-plan-memory.md). Decisions: [notes](../../../notes/proposed/architecture/).

- A Goal owns its priority; a Plan keeps no copy and reads the priority of its goal on every preemption check.
- Keep the preemption matrix: NORMAL is preempted by LOCKED and EMERGENCY, LOCKED only by EMERGENCY, and EMERGENCY by nothing.
- Give an entity one active goal and one plan; a sub-goal is a plan step with its own plan, is not stored as a long-term goal, and never enters the world save.
- Keep short-term perception and mid-term state in runtime memory; write only retained long-term goals, the active goal id, and confirmed knowledge to the world save through the loader adapter's save hook.
- Never write plans, sub-goals, sub-goal progress, paused plans, or World Memory paths to the world save.
- Promote a percept to mid-term state or a long-term goal only after decision screening and orchestrator confirmation, and to structured knowledge only after repeated validation and owner confirmation; behaviour and orchestration must not write memory directly.
- Treat World Memory as a shared, read-only world memory service: only its own collection and invalidation mechanisms write or evict; an entity keeps no copied path and a Goal reads trails only through the Olfactory Sniff by position.
- Keep one bounded stack per entity with oldest-node eviction and time-window expiry; World Memory is not an event stream, replay, or vector store.
- Keep one orchestration driver seam; model and code or script drivers share goal, plan, preemption, completion, sandbox, and safety rules, and a driver never owns a goal.

## Done criteria

- Every domain requirement an agent must obey is reachable from this page
- No product-specific requirement lives only in `docs/` or only in chat
- Every EntityAI design decision is recorded as a one-decision note under `.agents/notes/` and linked from the detailed design

Category index: [rule.md](../rule.md).
