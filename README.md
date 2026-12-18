# sinecraft-companions

English | [中文](README.zh.md)

Minecraft **26.4** (Fabric / NeoForge / Forge, Java 25) entity AI and golem multi-mod suite. The overall project is `sinecraft-companions`; its two built-in mods are the entity AI framework `sinecraft-entity-ai` and the golems mod `golems`. Three standalone mods are managed in the same repository as git submodules: `autoi18n`, `autoupgrade`, and `conflict-resolution`.

## Modules

| Path | Mod ID | Responsibility |
| --- | --- | --- |
| `mods/entity-ai` | `sinecraft_entity_ai` | Entity AI framework: knowledge / memory / orchestration (including decision) / behavior capability layers. Merges the algorithm and capability tools (former core: danger assessment, value scoring, cost calculation, comparison / decay / threshold / derivation pure functions, world queries; movement / attack / sensing tools abstracted as MCP-style interfaces) and scheduling storage (former team: virtual entities, external control contracts, orchestration scheduling, memory storage). Pure code, no free model reasoning |
| `mods/golems` | `companion_golems` | Golem mod: iron / copper / gold master-servant golems and later golem entity extensions; depends on the entity-ai framework, and does not build its own AI framework inside the mod |

Dependency direction: `golems` depends on `sinecraft-entity-ai`; entity-ai does not depend on golems.

## Submodule mods

Each of these mods keeps its own repository, commit history, and release workflow; this repository pins the commit each one is checked out at.

| Path | Repository | Responsibility |
| --- | --- | --- |
| `mods/autoi18n` | [sinecraft-dev/autoi18n](https://github.com/sinecraft-dev/autoi18n) | Client-side runtime i18n for Fabric, NeoForge, and Forge, Minecraft 1.20.1 to 26.4 |
| `mods/autoupgrade` | [sinecraft-dev/autoupgrade](https://github.com/sinecraft-dev/autoupgrade) | Instance bundle upgrade and AutoModpack-compatible server mod sync |
| `mods/conflict-resolution` | [sinecraft-dev/ConflictResolution](https://github.com/sinecraft-dev/ConflictResolution) | Conflict Resolution page for the key binds screen |

Clone with `git clone --recurse-submodules`, or run `git submodule update --init --recursive` after cloning. A change inside one of them is committed and pushed in its own repository first, then the new commit is recorded here.

Cancelled (dropped modules and dependencies): `follow`, `patrol`, `team-assist`, `goal-extension`, `animal-transport`, `animal-flocks`, `companions-all`.

## Layer definitions

- **Knowledge**: structured records, not natural language: food / hostile / friendly / neutral entity ID lists, available capability IDs, thresholds and transition conditions, sensing channel configuration; independent of memory, and rule updates require user confirmation.
- **Memory**: entity tables, long-term goals, mid-term state, short-term sensing and limited world data; all numbers and state identifiers, no text; decision making provides change verdicts, and the memory system writes back by policy.
- **Decision (a capability inside orchestration)**: sets goals and priorities, initiates goal and plan changes; memory write-back is executed by the memory system by policy, and decision making does not own the memory system; goal changes are initiated by decision making by value / evidence / level. Interruption is triggered after the sandbox safety policy checks danger, damage, violation, and infeasibility events, then aborts and reports; decision making re-evaluates goals and priorities. The initiator of re-orchestration is pending confirmation, and nothing is assumed by the material.
- **Orchestration**: organises capabilities / tools and legal action sequences; goals are delivered by decision making inside orchestration, and orchestration does not own goal lifecycle control; sub-goal execution expands along parent-goal dependencies and is not an independent long-term goal.
- **Behavior capability**: actions, tools, sensing / communication / pathfinding / evaluation and other non-mutating capabilities; capabilities are never triggered automatically, and are called on demand.
- **core algorithms / tools**: provide pure algorithms and world queries, make no unified ruling, and hold no runtime state.
- **MC rule sandbox**: capability interface whitelist, parameter validation, deterministic execution, permission governance; makes no decisions, and only constrains orchestration and behavior execution.
- **Model access (not connected yet)**: in the prototype stage a general model (DeepSeek / Flash) calls MCPServer through an MCP client; capabilities are wrapped as MCP tools (name, function, parameter schema, cost, applicability conditions) and validated by the sandbox permission policy; the final tiny model is connected in-JVM through JNI under the same interface constraints; no LLM orchestration is introduced, and model output function selection and parameters are validated and sandboxed before execution.

## Directory conventions

```
mods/entity-ai/              entity AI framework
  src/main/java              loader-independent shared implementation
  src/main/resources         shared resources
  <loader>-26.4/             loader project: entry classes, metadata, platform code
mods/golems/                 golems mod (same layout)
mods/autoi18n/               autoi18n submodule, built by its own Gradle build
mods/autoupgrade/            autoupgrade submodule, built by its own Gradle build
mods/conflict-resolution/    conflict-resolution submodule, built by its own Gradle build
gradle/<loader>-26.4.gradle  shared Gradle configuration per loader
```

## Build

```powershell
.\gradlew.bat :mods:entity-ai:fabric-26.4:build
.\gradlew.bat :mods:entity-ai:neoforge-26.4:build
.\gradlew.bat :mods:entity-ai:forge-26.4:build
.\gradlew.bat :mods:golems:fabric-26.4:build
```

Artifacts land in each project's `build/libs/`. The three submodule mods are not part of this Gradle build; build each one from its own directory with its own `gradlew.bat`.

## Minimal loop prototype (pure Java)

The first version of `sinecraft-entity-ai` is a pure-Java model-driven loop:

`observation -> model picks one capability + arguments -> sandbox validates -> execute -> short-term memory`

- `ModelClient` is the model interface; `OpenAiCompatibleModelClient` connects to a local OpenAI-compatible endpoint (Ollama `http://127.0.0.1:11434/v1` by default, or llama.cpp server `http://127.0.0.1:8080/v1`).
- Capabilities declare parameter schemas; `CapabilitySandbox` rejects unknown/disabled capabilities and invalid arguments before execution.
- `AgentMemory` is a bounded ring buffer; model calls in the Fabric prototype run off-thread while capability execution stays on the server thread.

Console simulation (no Minecraft needed):

```powershell
.\gradlew.bat --offline --configure-on-demand :mods:entity-ai:fabric-26.4:test
java -cp mods\entity-ai\fabric-26.4\build\classes\java\main dev.sinecraft.companions.entityai.demo.SimulatedWorldDemo --model qwen3.5:4b --url http://127.0.0.1:11434/v1
```

In Fabric, the prototype registers `/sinecraft-entity-ai`:

```text
/sinecraft-entity-ai attach <model-name>   attach to the nearest mob within 16 blocks and let the model drive it
/sinecraft-entity-ai gather [model-name]   walk every non-player living entity within 16 blocks toward you, no model call
/sinecraft-entity-ai status                show active sessions and the direct-approach host tick cost
/sinecraft-entity-ai detach                stop and release control in this dimension
```

Set `ENTITY_AI_MODEL_URL` (or JVM property `sinecraft.entityai.model.url`) to change the endpoint.

The Fabric prototype registers 118 demo capabilities in `DemoCapabilityCatalog` / `DemoCapabilityExtras`, grouped as:

- core / group: `approach_player`, `gather_around_player`, `follow_player`, `circle_player`, `come_to_player`, `stay_near_player`, `surround_player`, `line_up`, `spread_out`, `follow_nearest_mob`, `flee_from_player`, `wait`, `hold`, `stop`
- movement: `move_to`, `walk_to`, `sprint_to`, `move_relative`, `move_forward/backward`, `strafe_left/right`, `jump`, `stop_moving`, `look_at`, `look_at_player`, `look_at_nearest_mob`, `turn_yaw`, `set_yaw`, `set_pitch`, `face_cardinal`, `wander`, `wander_near_player`, `swim_up/down`, `set_walk_speed`
- self state: `heal_self`, `set_health`, `extinguish`, `set_on_fire`, `set_invisible/silent/glowing/no_gravity/no_ai`, `restore_ai`, `set_persistent`, `set_baby/adult`, `set_custom_name`, `clear_custom_name`, `set_name_visible`, `equip_*` (6 slots), `clear_equipment`, `tame_all`, `untame_all`, `sit_all`, `stand_all`, `set_sprinting/swimming/left_handed`, `set_air_supply`, `set_hurt_cooldown`
- inspection: `scan_surroundings`, `list_nearby_mobs/players`, `count_mobs`, `find_nearest_mob/player`, `get_self_status/health/position/player_position/distance_to_player/time_of_day/weather/dimension/block_at/block_below/light_level/biome/look_direction/equipment/target/entities_in_front/entity_details/player_status`, `is_block_solid`, `is_in_water/on_ground/in_lava`
- combat: `attack_nearest_hostile`, `attack_type`, `set_target_nearest_hostile`, `clear_target`, `stop_attacking`, `chase_target`, `flee_from_target`, `defend_player`, `set_aggressive`, `flee_from_nearest_hostile`
- world: `break_block`, `break_block_below/in_front`, `open_door/close_door/toggle_door`, `open/close/toggle_nearest_door`, `press_button`, `toggle_powered_block`, `play_sound`, `spawn_particles`, `spawn_heart/happy_particles`, `break_nearest_logs/leaves`, `extinguish_fire_at`

In Fabric, `attach <model>` drives one nearest mob through its own agent (`EntityAgent` + shared `ModelService`). `gather` collects every non-player `LivingEntity` within 16 blocks and walks each one toward the player directly without a model call; an old `gather <model>` command line is still accepted and the model argument is ignored. `status` prints the direct-approach entity count and the host tick average, max, and last duration in milliseconds so the per-tick cost can be measured.

### Layered framework core (pure Java)

The loader-independent `mods/entity-ai/src/main/java` module contains the pure-code framework layers used by gameplay mods; it has no Minecraft dependency and runs in JVM unit tests:

- `knowledge`: immutable `KnowledgeBase` with structured `SpeciesTemplate` facts (food, prey, hostile, friendly, neutral, capabilities, thresholds, `SensingChannel`s); changes require a confirmed `KnowledgeUpdate` and produce a new version.
- `memory`: `EntityMemory` per entity with bounded TTL percepts, bounded per-target asymmetric relation pairs (LRU eviction), long-term `Goal`s, mid-term `PhysicalState` and `MentalState`, and a bounded `ActionOutcome` ring; reads use `MemoryView`, writes go through `MemoryWriter`.
- `decision`: `DecisionEngine` applies hard suppression first, turns danger above the tolerance into an `EMERGENCY` escape goal, then ranks candidates lexicographically by priority, species affinity, local relation, aggro band and lower cost without summing factors. Thresholds come from `DecisionConfig` supplied by gameplay mods.
- `orchestration`: `Orchestrator` runs `PlanStep`s through the existing `CapabilitySandbox`, enforces `NORMAL` / `LOCKED` / `EMERGENCY` preemption via `PriorityArbiter`, pauses before a step when `SafetyPolicy` reports an interrupt, keeps the paused plan for in-place resume, and reports outcomes to `OrchestrationListener` instead of writing memory itself.

Run their tests with:

```powershell
.\gradlew.bat --offline --configure-on-demand :mods:entity-ai:fabric-26.4:test
```

The Fabric entity agents still use the model-driven loop prototype; wiring them onto the layered core and assembling NeoForge / Forge are the next steps.

### In-project dev client with the test-instance mods

`mods/entity-ai/fabric-26.4/test-mods/` mirrors the third-party mods from the manual test instance (`D:\PCL\.minecraft\versions\26.4-Fabric 0.20.1-i18n-test\mods`, excluding `sinecraft-entity-ai` and `fabric-api`). They are added as `runtimeOnly` file dependencies so `runClient` reproduces that modded environment. MC 26.4 ships unobfuscated, so no remapping is needed.

- VS Code: run task or launch config **entity-ai: Fabric Client** (`.vscode/tasks.json`, `.vscode/launch.json`), or `.\gradlew.bat --offline --configure-on-demand :mods:entity-ai:fabric-26.4:runClient`.
- `Flashback-0.50.0-for-MC26.4.jar` is kept in `test-mods-excluded/`: it crashes the dev client at startup (ImGui font assertion).
- Override the folder with `-PentityAiTestModsDir=<path>` if needed. The dev run directory is `mods/entity-ai/fabric-26.4/run/`.

## Agent layer

Rules, references, skills, templates, notes, the task board, and the council live under [.agents](.agents/AGENTS.md); read [AGENTS.md](AGENTS.md) first.

## References

- Design and implementation checklist: [docs/implementation-checklist.md](docs/implementation-checklist.md)
- Idea log: [docs/ideas.md](docs/ideas.md)
- 26.4 vanilla mob inventory: [docs/mob-inventory.md](docs/mob-inventory.md)
- Architecture diagrams: [docs/state-behavior-diagram.png](docs/state-behavior-diagram.png), [docs/module-diagram.png](docs/module-diagram.png)

## Current status

- `mods/entity-ai` contains the pure-Java minimal loop prototype and the layered framework core: knowledge, memory, decision and orchestration, covered by pure-Java tests (Fabric demo integrated; NeoForge/Forge entry points are minimal and not yet assembled). The Fabric entity agents still run on the model-driven loop; Rust, JNI, persistent storage, world-query/adaptation wiring and the remaining checklist items are not implemented yet.
- The old `libs/companion-core` and the `bundles/companions-all` directories are pre-migration shells / legacy directories, to be migrated to the two-mod structure; the new maven_group package name is pending confirmation.