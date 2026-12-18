# Multi-version support

## Context

The parent project builds `entity-ai` and `golems` for Minecraft 26.4 only: `settings.gradle` hardcodes the three `26.4` loader projects, `gradle\fabric-26.4.gradle`, `gradle\forge-26.4.gradle`, and `gradle\neoforge-26.4.gradle` carry that version, and `gradle.properties` holds one `minecraft_version=26.4` and `java_version=25`. The three submodule mods already span more versions through three different layouts: `autoi18n` has nine `platforms\<loader>-<mc>` projects from 1.20.1 to 26.4 over shared `core`, `client-common`, and adapter modules; `conflict-resolution` builds 26.1.2, 26.2, 26.3, and 26.4 from one build parameterized by `-Pminecraft`; `autoupgrade` keeps one nested Gradle project per version under `versions\` plus `platforms\` for 26.4. The owner asked for multi-version support management and for this request to be recorded, deliberated, and scheduled before any implementation. Route selection is tracked in [D-001](../../../council/records/D-001.json); the target versions are the owner's choice in [C-014](../../../../CONFIRM.md).

## Options

| Option | Gain | Cost |
| ---- | ---- | ---- |
| Per-loader-version build units driven by one declared version matrix, keeping `mods\<mod>\<loader>-<mc>` and adding `gradle\<loader>-<mc>.gradle` and per-version properties | Matches the current layout and the loader boundary rule; every unit builds, tests, and ships alone | One directory, Gradle script, and run configuration per loader and version; the matrix lists can drift without a generator |
| One build per mod and loader parameterized by `-Pminecraft=<mc>`, switching version source sets in the conflict-resolution style | Fewer directories; adding a version adds property rows and a source-set variant | IDE runs need a selected property; the path convention in the project rule must be amended; version-specific imports leak into shared code more easily |
| Registry only: document the submodules' supported versions and keep `entity-ai` and `golems` on 26.4 | No Gradle restructuring | The built-in mods have no multi-version baseline; adopting another version repeats this decision |

## Decision

The suite will manage multi-version support through one declared version matrix that lists every supported Minecraft version and loader per mod, with `entity-ai` and `golems` gaining one build unit per loader and version chosen in [C-014](../../../../CONFIRM.md), following the route selected in [D-001](../../../council/records/D-001.json); the submodules keep their own builds and contribute only matrix rows. The binding boundary stays in the [project rule](../../../rules/project/sinecraft-companions/rule.md): classes that import Minecraft, loader, or Mixin types stay under their own loader-version project, and no loader's Minecraft body is shared with another loader.

## Consequences

- Every supported version has a named artifact, build command, and acceptance test, and the README and `docs\architecture.md` can state one matrix instead of three different layouts.
- Each new Minecraft version for `entity-ai` or `golems` costs one project directory, one shared Gradle script per loader version, and matching run configurations; the matrix generator or sync check becomes a follow-up task.
- The submodules are not restructured and keep their own release workflows; only their matrix rows are mirrored.
- Until `docs\architecture.md` exists (T-014) the build-unit registry has no home, and until [C-014](../../../../CONFIRM.md) is answered the target versions and loaders stay open.

## Validation

- The suite matrix matches the build files and publish workflows of `autoi18n`, `autoupgrade`, and `conflict-resolution`, and `settings.gradle` includes exactly the matrix entries of `entity-ai` and `golems`.
- One 26.4 unit and one newly added version unit each pass their own build and test task, and `mods\<mod>\src` contains no Minecraft, loader, or Mixin import.
- `pwsh scripts/check-workflow.ps1` and `node scripts/check-council.mjs` pass for the round and task rows.
