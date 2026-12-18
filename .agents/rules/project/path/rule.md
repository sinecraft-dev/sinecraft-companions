# rule

Companion file rule: [file/rule.md](../file/rule.md)

## Directories

Directory table of the repository: every directory outside generated build and run output, with a one-sentence purpose. Regenerate both tables after any structural change with the [project-rule-sync skill](../../../skills/project-rule-sync/SKILL.md). Generated output (`.gradle`, `build`, `bin`, `out`, `run`, `node_modules`) and the derived `.agents\index` and `.agents\worktrees` are excluded.

| Directory | Purpose |
| ---- | ---- |
| `.agents` | Agent configuration root: rules, references, skills, templates, notes, queue, council |
| `.agents\council` | Council: member seats, participation, and decision records |
| `.agents\council\records` | One JSON record per council decision round |
| `.agents\notes` | Decision and proposal notes, grouped by state and type |
| `.agents\notes\archived` | Archived notes, one subdirectory per type |
| `.agents\notes\archived\architecture` | Architecture notes in the archived state |
| `.agents\notes\archived\bug-fix` | Bug fix notes in the archived state |
| `.agents\notes\archived\feature` | Feature notes in the archived state |
| `.agents\notes\archived\process` | Process notes in the archived state |
| `.agents\notes\archived\simplification` | Simplification notes in the archived state |
| `.agents\notes\archived\testing` | Testing notes in the archived state |
| `.agents\notes\implemented` | Implemented notes, one subdirectory per type |
| `.agents\notes\implemented\architecture` | Architecture notes in the implemented state |
| `.agents\notes\implemented\bug-fix` | Bug fix notes in the implemented state |
| `.agents\notes\implemented\feature` | Feature notes in the implemented state |
| `.agents\notes\implemented\process` | Process notes in the implemented state |
| `.agents\notes\implemented\simplification` | Simplification notes in the implemented state |
| `.agents\notes\implemented\testing` | Testing notes in the implemented state |
| `.agents\notes\proposed` | Proposed notes, one subdirectory per type |
| `.agents\notes\proposed\architecture` | Architecture notes in the proposed state |
| `.agents\notes\proposed\bug-fix` | Bug fix notes in the proposed state |
| `.agents\notes\proposed\feature` | Feature notes in the proposed state |
| `.agents\notes\proposed\process` | Process notes in the proposed state |
| `.agents\notes\proposed\simplification` | Simplification notes in the proposed state |
| `.agents\notes\proposed\testing` | Testing notes in the proposed state |
| `.agents\notes\rejected` | Rejected notes, one subdirectory per type |
| `.agents\notes\rejected\architecture` | Architecture notes in the rejected state |
| `.agents\notes\rejected\bug-fix` | Bug fix notes in the rejected state |
| `.agents\notes\rejected\feature` | Feature notes in the rejected state |
| `.agents\notes\rejected\process` | Process notes in the rejected state |
| `.agents\notes\rejected\simplification` | Simplification notes in the rejected state |
| `.agents\notes\rejected\testing` | Testing notes in the rejected state |
| `.agents\queue` | Task board: one row per request |
| `.agents\references` | References layer: why a requirement exists, with sources |
| `.agents\references\agent` | Agent layer knowledge base entry point |
| `.agents\references\agent\capability` | Agent layer knowledge: Capability |
| `.agents\references\agent\memory` | Agent layer knowledge: Memory |
| `.agents\references\agent\note` | Agent layer knowledge: Note |
| `.agents\references\agent\reference` | Agent layer knowledge: Reference |
| `.agents\references\agent\rule` | Agent layer knowledge: Rule |
| `.agents\references\agent\skill` | Agent layer knowledge: Skill |
| `.agents\references\code` | Coding knowledge base entry point |
| `.agents\references\code\comment` | Coding knowledge: Comment |
| `.agents\references\code\cpp` | C++ language knowledge base: sources and conventions |
| `.agents\references\code\csharp` | C# language knowledge base: sources and conventions |
| `.agents\references\code\css` | CSS language knowledge base: sources and conventions |
| `.agents\references\code\go` | Go language knowledge base: sources and conventions |
| `.agents\references\code\html` | HTML language knowledge base: sources and conventions |
| `.agents\references\code\java` | Java language knowledge base: sources and conventions |
| `.agents\references\code\javascript` | JavaScript language knowledge base: sources and conventions |
| `.agents\references\code\kotlin` | Kotlin language knowledge base: sources and conventions |
| `.agents\references\code\module` | Coding knowledge: Module |
| `.agents\references\code\python` | Python language knowledge base: sources and conventions |
| `.agents\references\code\quality` | Coding knowledge: Quality |
| `.agents\references\code\react` | React language knowledge base: sources and conventions |
| `.agents\references\code\rust` | Rust language knowledge base: sources and conventions |
| `.agents\references\code\script` | Coding knowledge: Script |
| `.agents\references\code\style` | Coding knowledge: Style |
| `.agents\references\code\swift` | Swift language knowledge base: sources and conventions |
| `.agents\references\code\symbols` | Coding knowledge: Symbols |
| `.agents\references\code\test` | Coding knowledge: Test |
| `.agents\references\code\typescript` | TypeScript language knowledge base: sources and conventions |
| `.agents\references\code\vue` | Vue language knowledge base: sources and conventions |
| `.agents\references\docs` | Documentation knowledge base entry point |
| `.agents\references\docs\agents` | Documentation knowledge: Agents |
| `.agents\references\docs\design` | Documentation knowledge: Design |
| `.agents\references\docs\i18n` | Documentation knowledge: I18n |
| `.agents\references\docs\lifecycle` | Documentation knowledge: Lifecycle |
| `.agents\references\docs\maintenance` | Documentation knowledge: Maintenance |
| `.agents\references\docs\readme` | Documentation knowledge: Readme |
| `.agents\references\docs\template` | Documentation knowledge: Template |
| `.agents\references\docs\wording` | Documentation knowledge: Wording |
| `.agents\references\docs\writing` | Documentation knowledge: Writing |
| `.agents\references\opensource` | Open source knowledge base entry point |
| `.agents\references\opensource\license` | Open source knowledge: License |
| `.agents\references\opensource\release` | Open source knowledge: Release |
| `.agents\references\opensource\repo` | Open source knowledge: Repo |
| `.agents\references\project` | Project knowledge base entry point |
| `.agents\references\project\ci` | Project knowledge: Ci |
| `.agents\references\project\config` | Project knowledge: Config |
| `.agents\references\project\sinecraft-companions` | Knowledge base for project-owned requirements |
| `.agents\references\project\unit` | Project knowledge: Unit |
| `.agents\references\workflow` | Workflow knowledge base entry point |
| `.agents\references\workflow\authorization` | Workflow knowledge: Authorization |
| `.agents\references\workflow\branch` | Workflow knowledge: Branch |
| `.agents\references\workflow\concurrency` | Workflow knowledge: Concurrency |
| `.agents\references\workflow\confirmation` | Workflow knowledge: Confirmation |
| `.agents\references\workflow\council` | Workflow knowledge: Council |
| `.agents\references\workflow\identity` | Workflow knowledge: Identity |
| `.agents\references\workflow\intake` | Workflow knowledge: Intake |
| `.agents\references\workflow\management` | Workflow knowledge: Management |
| `.agents\references\workflow\release` | Workflow knowledge: Release |
| `.agents\references\workflow\requirement` | Workflow knowledge: Requirement |
| `.agents\references\workflow\review` | Workflow knowledge: Review |
| `.agents\rules` | Rules layer: what must be done, one rule.md per topic |
| `.agents\rules\agent` | Agent layer rules: how rules, references, skills, notes, and memory are written |
| `.agents\rules\agent\capability` | Agent rule: Capability |
| `.agents\rules\agent\memory` | Agent rule: Memory |
| `.agents\rules\agent\note` | Agent rule: Note |
| `.agents\rules\agent\reference` | Agent rule: Reference |
| `.agents\rules\agent\rule` | Agent rule: Rule |
| `.agents\rules\agent\skill` | Agent rule: Skill |
| `.agents\rules\code` | Coding rules: six foundational topics and the language matrix |
| `.agents\rules\code\comment` | Comment rule: why-only comments, documentation comments, TODO ownership, prohibitions |
| `.agents\rules\code\cpp` | C++ language rule: RAII, smart pointers, CMake, header boundaries, sanitizers |
| `.agents\rules\code\csharp` | C# language rule: Nullable reference types, async with CancellationToken, analyzers |
| `.agents\rules\code\css` | CSS language rule: Cascade and specificity, BEM / utilities, design tokens, avoid !important |
| `.agents\rules\code\go` | Go language rule: %w error wrapping, package layout, consumer-defined interfaces, goroutines and context |
| `.agents\rules\code\html` | HTML language rule: Semantic elements, label association, alt and ARIA, document structure |
| `.agents\rules\code\java` | Java language rule: Packages and modules, JUnit 5, Maven / Gradle, immutable objects |
| `.agents\rules\code\javascript` | JavaScript language rule: ESM / CJS boundaries, async errors, strict equality, compatibility targets |
| `.agents\rules\code\kotlin` | Kotlin language rule: Null safety, structured concurrency with coroutines, Gradle KTS, sealed types |
| `.agents\rules\code\module` | Module rule: boundaries, dependency direction, cycles, shared code, build units |
| `.agents\rules\code\python` | Python language rule: Type annotations, virtual environments and lock files, ruff / mypy, package layout |
| `.agents\rules\code\quality` | Code quality rule: error handling, boundary validation, timeouts, logging, dependencies |
| `.agents\rules\code\react` | React language rule: Function components and Hooks rules, dependency arrays, minimal state |
| `.agents\rules\code\rust` | Rust language rule: Ownership and borrowing, Result propagation, clippy, cargo workspaces, unsafe boundaries |
| `.agents\rules\code\script` | Script rule: shape, exit codes, output, blast radius, registration |
| `.agents\rules\code\style` | Coding style rule: naming, formatting, imports, size thresholds, directory layout |
| `.agents\rules\code\swift` | Swift language rule: SwiftPM, value types first, async / await with actors |
| `.agents\rules\code\symbols` | Symbol index rule: query the index before adding a function, component, class, or route |
| `.agents\rules\code\test` | Testing rule: layers, naming, isolation, failing test first for defects |
| `.agents\rules\code\typescript` | TypeScript language rule: Strict mode, unknown over any, type narrowing, ESM and build output |
| `.agents\rules\code\vue` | Vue language rule: SFC and script setup, Composition API, explicit props and emits |
| `.agents\rules\docs` | Documentation rules: README, AGENTS, writing, templates, lifecycle, maintenance |
| `.agents\rules\docs\agents` | Docs rule: Agents |
| `.agents\rules\docs\design` | Docs rule: Design |
| `.agents\rules\docs\i18n` | Docs rule: I18n |
| `.agents\rules\docs\lifecycle` | Docs rule: Lifecycle |
| `.agents\rules\docs\maintenance` | Docs rule: Maintenance |
| `.agents\rules\docs\readme` | Docs rule: Readme |
| `.agents\rules\docs\template` | Docs rule: Template |
| `.agents\rules\docs\wording` | Docs rule: Wording |
| `.agents\rules\docs\writing` | Docs rule: Writing |
| `.agents\rules\opensource` | Open source rules: repository files, licensing, releases |
| `.agents\rules\opensource\license` | Opensource rule: License |
| `.agents\rules\opensource\release` | Opensource rule: Release |
| `.agents\rules\opensource\repo` | Opensource rule: Repo |
| `.agents\rules\project` | Project rules: structure tables, build units, configuration, continuous integration, project domain |
| `.agents\rules\project\ci` | Continuous integration rule: permissions, pinning, provenance |
| `.agents\rules\project\config` | Repository configuration rule: editor, git attributes, ignore patterns |
| `.agents\rules\project\file` | File table of the repository, regenerated from the tree |
| `.agents\rules\project\path` | Directory table of the repository, regenerated from the tree |
| `.agents\rules\project\sinecraft-companions` | Project-owned domain requirements for sinecraft-companions |
| `.agents\rules\project\unit` | Build unit rule: the change boundary and its registry |
| `.agents\rules\workflow` | Workflow rules: intake, requirement, confirmation, concurrency, council, authorization, branch, review, release |
| `.agents\rules\workflow\authorization` | Workflow rule: Authorization |
| `.agents\rules\workflow\branch` | Workflow rule: Branch |
| `.agents\rules\workflow\concurrency` | Workflow rule: Concurrency |
| `.agents\rules\workflow\confirmation` | Workflow rule: Confirmation |
| `.agents\rules\workflow\council` | Workflow rule: Council |
| `.agents\rules\workflow\identity` | Workflow rule: Identity |
| `.agents\rules\workflow\intake` | Workflow rule: Intake |
| `.agents\rules\workflow\management` | Workflow rule: Management |
| `.agents\rules\workflow\release` | Workflow rule: Release |
| `.agents\rules\workflow\requirement` | Workflow rule: Requirement |
| `.agents\rules\workflow\review` | Workflow rule: Review |
| `.agents\skills` | Skills layer: ordered steps for one task, one SKILL.md per directory |
| `.agents\skills\agent` | Write or revise rules, references, skills, and templates under .agents |
| `.agents\skills\agent-notes` | Record decisions and proposals in .agents/notes with the right state and type |
| `.agents\skills\code` | Apply coding rules for a language, pick the matching template, and self-check quality, comments, and tests |
| `.agents\skills\code-pre-push` | Choose the smallest test and check set for the outgoing diff |
| `.agents\skills\code-review` | Review code changes against the language and quality rules with evidence |
| `.agents\skills\code-simplify` | Find and remove dead code, duplication, and speculative abstractions with evidence |
| `.agents\skills\code-symbols` | Reuse existing code by querying the project symbol index before writing a new function, method, class, component, or route |
| `.agents\skills\docs` | Write, restructure, and pair repository documentation |
| `.agents\skills\docs-prose-audit` | Audit prose and comments for leaked reasoning and change narration |
| `.agents\skills\docs-review` | Review documentation for structure, single source of truth, links, and pairing |
| `.agents\skills\docs-translate` | Maintain English and Chinese document pairs - switchers, structure alignment, terminology |
| `.agents\skills\opensource` | Prepare and release an open-source repository - required files, versioning, changelog, licensing |
| `.agents\skills\opensource-pr` | Write or update a pull request description from the repository template |
| `.agents\skills\opensource-release` | Cut a release - changelog, semantic version, upgrade notes, and tag |
| `.agents\skills\project` | Initialise a project from this template and keep its structure tables true |
| `.agents\skills\project-init` | Initialize a new project from this template directory and file rules |
| `.agents\skills\project-rule-sync` | Regenerate the directory and file tables after structural changes |
| `.agents\skills\workflow` | Route any incoming request through the task board and the confirmation queue before coding, and split the work into parallel units |
| `.agents\skills\workflow-concurrency` | Split a queued task into parallel units with disjoint paths and validate the batch once |
| `.agents\skills\workflow-confirmation` | Turn an answered confirmation row into a note and unblock the queued task |
| `.agents\skills\workflow-council` | Convene evidence-based route decisions with represented interests and recorded ballots |
| `.agents\skills\workflow-intake` | Record a request on the task board and park open questions in the confirmation queue |
| `.agents\skills\workflow-requirement` | Turn a new idea or request into a one-page requirement record that passes the necessity gate |
| `.agents\templates` | Templates layer: skeletons to copy, one per artifact |
| `.agents\templates\agent` | Agent layer templates index |
| `.agents\templates\agent\note` | Agent layer template: Note |
| `.agents\templates\agent\skill` | Agent layer template: Skill |
| `.agents\templates\code` | Coding templates index |
| `.agents\templates\code\comment` | Coding template: Comment |
| `.agents\templates\code\cpp` | Coding template: Cpp |
| `.agents\templates\code\csharp` | Coding template: Csharp |
| `.agents\templates\code\css` | Coding template: Css |
| `.agents\templates\code\go` | Coding template: Go |
| `.agents\templates\code\html` | Coding template: Html |
| `.agents\templates\code\java` | Coding template: Java |
| `.agents\templates\code\javascript` | Coding template: Javascript |
| `.agents\templates\code\kotlin` | Coding template: Kotlin |
| `.agents\templates\code\python` | Coding template: Python |
| `.agents\templates\code\react` | Coding template: React |
| `.agents\templates\code\rust` | Coding template: Rust |
| `.agents\templates\code\script` | Coding template: Script |
| `.agents\templates\code\swift` | Coding template: Swift |
| `.agents\templates\code\typescript` | Coding template: Typescript |
| `.agents\templates\code\vue` | Coding template: Vue |
| `.agents\templates\docs` | Documentation templates index |
| `.agents\templates\docs\architecture` | Documentation template: Architecture |
| `.agents\templates\docs\design` | Documentation template: Design |
| `.agents\templates\docs\release-notes` | Documentation template: Release Notes |
| `.agents\templates\docs\runbook` | Documentation template: Runbook |
| `.agents\templates\docs\test-plan` | Documentation template: Test Plan |
| `.agents\templates\docs\test-report` | Documentation template: Test Report |
| `.agents\templates\opensource` | Open source templates index |
| `.agents\templates\opensource\changelog` | Open source template: Changelog |
| `.agents\templates\opensource\contributing` | Open source template: Contributing |
| `.agents\templates\opensource\pull-request` | Open source template: Pull Request |
| `.agents\templates\opensource\security` | Open source template: Security |
| `.agents\templates\project` | Project templates index |
| `.agents\templates\project\sinecraft-companions` | Project template: Sinecraft Companions |
| `.agents\templates\workflow` | Workflow templates index |
| `.agents\templates\workflow\confirmation` | Workflow template: Confirmation |
| `.agents\templates\workflow\council` | Workflow template: Council |
| `.agents\templates\workflow\milestone` | Workflow template: Milestone |
| `.agents\templates\workflow\queue` | Workflow template: Queue |
| `.agents\templates\workflow\release-checklist` | Workflow template: Release Checklist |
| `.agents\templates\workflow\requirement` | Workflow template: Requirement |
| `.agents\templates\workflow\risk-register` | Workflow template: Risk Register |
| `.claude` | Claude configuration: skills pointer file |
| `.githooks` | Git hooks that run the repository gates before a commit lands |
| `.github` | GitHub configuration: skill and instruction pointer files |
| `.github\workflows` | GitHub Actions workflows |
| `.vscode` | VS Code settings: launch configurations and MCP server registration |
| `bundles` | Distribution bundles |
| `bundles\companions-all` | Cancelled all-in-one bundle shell, pending cleanup |
| `docs` | Project documentation and diagrams |
| `docs\design` | Detailed designs, one build unit or feature per document in an English and Chinese pair |
| `gradle` | Shared Gradle scripts, one per loader |
| `gradle\wrapper` | Gradle wrapper files |
| `libs` | Legacy shared modules, pending migration |
| `libs\companion-core` | Legacy companion-core module, pending migration into the two-mod layout |
| `libs\companion-core\fabric-26.4` | Companion Core Fabric project: entry class, metadata, platform code |
| `libs\companion-core\fabric-26.4\src` | Companion Core shared source set |
| `libs\companion-core\fabric-26.4\src\main` | Main source set |
| `libs\companion-core\fabric-26.4\src\main\java` | Java sources |
| `libs\companion-core\fabric-26.4\src\main\java\dev` | Java package dev |
| `libs\companion-core\fabric-26.4\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `libs\companion-core\fabric-26.4\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `libs\companion-core\fabric-26.4\src\main\java\dev\sinecraft\companions\core` | Java package dev.sinecraft.companions.core |
| `libs\companion-core\fabric-26.4\src\main\java\dev\sinecraft\companions\core\fabric` | Java package dev.sinecraft.companions.core.fabric |
| `libs\companion-core\fabric-26.4\src\main\resources` | Resources: assets and loader metadata |
| `libs\companion-core\forge-26.4` | Companion Core Forge project: entry class, metadata, platform code |
| `libs\companion-core\forge-26.4\src` | Companion Core shared source set |
| `libs\companion-core\forge-26.4\src\main` | Main source set |
| `libs\companion-core\forge-26.4\src\main\java` | Java sources |
| `libs\companion-core\forge-26.4\src\main\java\dev` | Java package dev |
| `libs\companion-core\forge-26.4\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `libs\companion-core\forge-26.4\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `libs\companion-core\forge-26.4\src\main\java\dev\sinecraft\companions\core` | Java package dev.sinecraft.companions.core |
| `libs\companion-core\forge-26.4\src\main\java\dev\sinecraft\companions\core\forge` | Java package dev.sinecraft.companions.core.forge |
| `libs\companion-core\forge-26.4\src\main\resources` | Resources: assets and loader metadata |
| `libs\companion-core\forge-26.4\src\main\resources\META-INF` | Loader metadata |
| `libs\companion-core\neoforge-26.4` | Companion Core NeoForge project: entry class, metadata, platform code |
| `libs\companion-core\neoforge-26.4\src` | Companion Core shared source set |
| `libs\companion-core\neoforge-26.4\src\main` | Main source set |
| `libs\companion-core\neoforge-26.4\src\main\java` | Java sources |
| `libs\companion-core\neoforge-26.4\src\main\java\dev` | Java package dev |
| `libs\companion-core\neoforge-26.4\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `libs\companion-core\neoforge-26.4\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `libs\companion-core\neoforge-26.4\src\main\java\dev\sinecraft\companions\core` | Java package dev.sinecraft.companions.core |
| `libs\companion-core\neoforge-26.4\src\main\java\dev\sinecraft\companions\core\neoforge` | Java package dev.sinecraft.companions.core.neoforge |
| `libs\companion-core\neoforge-26.4\src\main\resources` | Resources: assets and loader metadata |
| `libs\companion-core\neoforge-26.4\src\main\resources\META-INF` | Loader metadata |
| `libs\companion-core\src` | Companion Core shared source set |
| `libs\companion-core\src\main` | Main source set |
| `libs\companion-core\src\main\java` | Java sources |
| `libs\companion-core\src\main\java\dev` | Java package dev |
| `libs\companion-core\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `libs\companion-core\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `libs\companion-core\src\main\java\dev\sinecraft\companions\core` | Java package dev.sinecraft.companions.core |
| `libs\companion-core\src\main\java\dev\sinecraft\companions\core\behavior` | Java package dev.sinecraft.companions.core.behavior |
| `libs\companion-core\src\main\java\dev\sinecraft\companions\core\world` | Java package dev.sinecraft.companions.core.world |
| `libs\companion-core\src\main\resources` | Resources: assets and loader metadata |
| `libs\companion-core\src\main\resources\assets` | Client assets |
| `libs\companion-core\src\main\resources\assets\companion_core` | Assets for namespace companion_core |
| `libs\companion-core\src\main\resources\assets\companion_core\lang` | Localization files |
| `libs\companion-core\src\minecraft` | Minecraft-dependent source set |
| `libs\companion-core\src\minecraft\java` | Minecraft-dependent Java sources |
| `libs\companion-core\src\minecraft\java\dev` | Java package dev |
| `libs\companion-core\src\minecraft\java\dev\sinecraft` | Java package dev.sinecraft |
| `libs\companion-core\src\minecraft\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `libs\companion-core\src\minecraft\java\dev\sinecraft\companions\core` | Java package dev.sinecraft.companions.core |
| `libs\companion-core\src\minecraft\java\dev\sinecraft\companions\core\minecraft` | Java package dev.sinecraft.companions.core.minecraft |
| `libs\companion-core\src\test` | Test source set |
| `libs\companion-core\src\test\java` | Test Java sources |
| `libs\companion-core\src\test\java\dev` | Test package dev |
| `libs\companion-core\src\test\java\dev\sinecraft` | Test package dev.sinecraft |
| `libs\companion-core\src\test\java\dev\sinecraft\companions` | Test package dev.sinecraft.companions |
| `libs\companion-core\src\test\java\dev\sinecraft\companions\core` | Test package dev.sinecraft.companions.core |
| `libs\companion-core\src\test\java\dev\sinecraft\companions\core\behavior` | Test package dev.sinecraft.companions.core.behavior |
| `libs\companion-core\src\test\java\dev\sinecraft\companions\core\world` | Test package dev.sinecraft.companions.core.world |
| `mods` | Mod projects, one directory per mod |
| `mods\autoi18n` | AutoI18n submodule: client-side runtime i18n mod |
| `mods\autoupgrade` | AutoUpgrade submodule: instance bundle upgrade and server mod sync mod |
| `mods\conflict-resolution` | Conflict Resolution submodule: key binds conflict resolution page |
| `mods\entity-ai` | Entity AI framework mod: knowledge, memory, orchestration, and behavior capability layers |
| `mods\entity-ai\fabric-26.4` | Entity Ai Fabric project: entry class, metadata, platform code |
| `mods\entity-ai\fabric-26.4\src` | Entity Ai shared source set |
| `mods\entity-ai\fabric-26.4\src\main` | Main source set |
| `mods\entity-ai\fabric-26.4\src\main\java` | Java sources |
| `mods\entity-ai\fabric-26.4\src\main\java\dev` | Java package dev |
| `mods\entity-ai\fabric-26.4\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `mods\entity-ai\fabric-26.4\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `mods\entity-ai\fabric-26.4\src\main\java\dev\sinecraft\companions\entityai` | Java package dev.sinecraft.companions.entityai |
| `mods\entity-ai\fabric-26.4\src\main\java\dev\sinecraft\companions\entityai\fabric` | Java package dev.sinecraft.companions.entityai.fabric |
| `mods\entity-ai\fabric-26.4\src\main\java\dev\sinecraft\companions\entityai\fabric\mixin` | Fabric mixin classes for the entity-ai mod |
| `mods\entity-ai\fabric-26.4\src\main\resources` | Resources: assets and loader metadata |
| `mods\entity-ai\forge-26.4` | Entity Ai Forge project: entry class, metadata, platform code |
| `mods\entity-ai\forge-26.4\src` | Entity Ai shared source set |
| `mods\entity-ai\forge-26.4\src\main` | Main source set |
| `mods\entity-ai\forge-26.4\src\main\java` | Java sources |
| `mods\entity-ai\forge-26.4\src\main\java\dev` | Java package dev |
| `mods\entity-ai\forge-26.4\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `mods\entity-ai\forge-26.4\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `mods\entity-ai\forge-26.4\src\main\java\dev\sinecraft\companions\entityai` | Java package dev.sinecraft.companions.entityai |
| `mods\entity-ai\forge-26.4\src\main\java\dev\sinecraft\companions\entityai\forge` | Java package dev.sinecraft.companions.entityai.forge |
| `mods\entity-ai\forge-26.4\src\main\resources` | Resources: assets and loader metadata |
| `mods\entity-ai\forge-26.4\src\main\resources\META-INF` | Loader metadata |
| `mods\entity-ai\neoforge-26.4` | Entity Ai NeoForge project: entry class, metadata, platform code |
| `mods\entity-ai\neoforge-26.4\src` | Entity Ai shared source set |
| `mods\entity-ai\neoforge-26.4\src\main` | Main source set |
| `mods\entity-ai\neoforge-26.4\src\main\java` | Java sources |
| `mods\entity-ai\neoforge-26.4\src\main\java\dev` | Java package dev |
| `mods\entity-ai\neoforge-26.4\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `mods\entity-ai\neoforge-26.4\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `mods\entity-ai\neoforge-26.4\src\main\java\dev\sinecraft\companions\entityai` | Java package dev.sinecraft.companions.entityai |
| `mods\entity-ai\neoforge-26.4\src\main\java\dev\sinecraft\companions\entityai\neoforge` | Java package dev.sinecraft.companions.entityai.neoforge |
| `mods\entity-ai\neoforge-26.4\src\main\resources` | Resources: assets and loader metadata |
| `mods\entity-ai\neoforge-26.4\src\main\resources\META-INF` | Loader metadata |
| `mods\entity-ai\src` | Entity Ai shared source set |
| `mods\entity-ai\src\main` | Main source set |
| `mods\entity-ai\src\main\java` | Java sources |
| `mods\entity-ai\src\main\java\dev` | Java package dev |
| `mods\entity-ai\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai` | Java package dev.sinecraft.companions.entityai |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\capability` | Java package dev.sinecraft.companions.entityai.capability |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\decision` | Java package dev.sinecraft.companions.entityai.decision |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\demo` | Java package dev.sinecraft.companions.entityai.demo |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\json` | Java package dev.sinecraft.companions.entityai.json |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\knowledge` | Java package dev.sinecraft.companions.entityai.knowledge |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\loop` | Java package dev.sinecraft.companions.entityai.loop |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\memory` | Java package dev.sinecraft.companions.entityai.memory |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\model` | Java package dev.sinecraft.companions.entityai.model |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\orchestration` | Java package dev.sinecraft.companions.entityai.orchestration |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\sandbox` | Java package dev.sinecraft.companions.entityai.sandbox |
| `mods\entity-ai\src\main\java\dev\sinecraft\companions\entityai\worldmemory` | Java package dev.sinecraft.companions.entityai.worldmemory |
| `mods\entity-ai\src\main\resources` | Resources: assets and loader metadata |
| `mods\entity-ai\src\main\resources\assets` | Client assets |
| `mods\entity-ai\src\main\resources\assets\sinecraft_entity_ai` | Assets for namespace sinecraft_entity_ai |
| `mods\entity-ai\src\main\resources\assets\sinecraft_entity_ai\lang` | Localization files |
| `mods\entity-ai\src\test` | Test source set |
| `mods\entity-ai\src\test\java` | Test Java sources |
| `mods\entity-ai\src\test\java\dev` | Test package dev |
| `mods\entity-ai\src\test\java\dev\sinecraft` | Test package dev.sinecraft |
| `mods\entity-ai\src\test\java\dev\sinecraft\companions` | Test package dev.sinecraft.companions |
| `mods\entity-ai\src\test\java\dev\sinecraft\companions\entityai` | Test package dev.sinecraft.companions.entityai |
| `mods\entity-ai\src\test\java\dev\sinecraft\companions\entityai\decision` | Test package dev.sinecraft.companions.entityai.decision |
| `mods\entity-ai\src\test\java\dev\sinecraft\companions\entityai\framework` | Test package dev.sinecraft.companions.entityai.framework |
| `mods\entity-ai\src\test\java\dev\sinecraft\companions\entityai\knowledge` | Test package dev.sinecraft.companions.entityai.knowledge |
| `mods\entity-ai\src\test\java\dev\sinecraft\companions\entityai\memory` | Test package dev.sinecraft.companions.entityai.memory |
| `mods\entity-ai\src\test\java\dev\sinecraft\companions\entityai\model` | Test package dev.sinecraft.companions.entityai.model |
| `mods\entity-ai\src\test\java\dev\sinecraft\companions\entityai\orchestration` | Test package dev.sinecraft.companions.entityai.orchestration |
| `mods\entity-ai\src\test\java\dev\sinecraft\companions\entityai\worldmemory` | Test package dev.sinecraft.companions.entityai.worldmemory |
| `mods\golems` | Golems mod: iron / copper / gold master-servant golems |
| `mods\golems\fabric-26.4` | Golems Fabric project: entry class, metadata, platform code |
| `mods\golems\fabric-26.4\src` | Golems shared source set |
| `mods\golems\fabric-26.4\src\main` | Main source set |
| `mods\golems\fabric-26.4\src\main\java` | Java sources |
| `mods\golems\fabric-26.4\src\main\java\dev` | Java package dev |
| `mods\golems\fabric-26.4\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `mods\golems\fabric-26.4\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `mods\golems\fabric-26.4\src\main\java\dev\sinecraft\companions\golems` | Java package dev.sinecraft.companions.golems |
| `mods\golems\fabric-26.4\src\main\java\dev\sinecraft\companions\golems\fabric` | Java package dev.sinecraft.companions.golems.fabric |
| `mods\golems\fabric-26.4\src\main\resources` | Resources: assets and loader metadata |
| `mods\golems\forge-26.4` | Golems Forge project: entry class, metadata, platform code |
| `mods\golems\forge-26.4\src` | Golems shared source set |
| `mods\golems\forge-26.4\src\main` | Main source set |
| `mods\golems\forge-26.4\src\main\java` | Java sources |
| `mods\golems\forge-26.4\src\main\java\dev` | Java package dev |
| `mods\golems\forge-26.4\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `mods\golems\forge-26.4\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `mods\golems\forge-26.4\src\main\java\dev\sinecraft\companions\golems` | Java package dev.sinecraft.companions.golems |
| `mods\golems\forge-26.4\src\main\java\dev\sinecraft\companions\golems\forge` | Java package dev.sinecraft.companions.golems.forge |
| `mods\golems\forge-26.4\src\main\resources` | Resources: assets and loader metadata |
| `mods\golems\forge-26.4\src\main\resources\META-INF` | Loader metadata |
| `mods\golems\neoforge-26.4` | Golems NeoForge project: entry class, metadata, platform code |
| `mods\golems\neoforge-26.4\src` | Golems shared source set |
| `mods\golems\neoforge-26.4\src\main` | Main source set |
| `mods\golems\neoforge-26.4\src\main\java` | Java sources |
| `mods\golems\neoforge-26.4\src\main\java\dev` | Java package dev |
| `mods\golems\neoforge-26.4\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `mods\golems\neoforge-26.4\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `mods\golems\neoforge-26.4\src\main\java\dev\sinecraft\companions\golems` | Java package dev.sinecraft.companions.golems |
| `mods\golems\neoforge-26.4\src\main\java\dev\sinecraft\companions\golems\neoforge` | Java package dev.sinecraft.companions.golems.neoforge |
| `mods\golems\neoforge-26.4\src\main\resources` | Resources: assets and loader metadata |
| `mods\golems\neoforge-26.4\src\main\resources\META-INF` | Loader metadata |
| `mods\golems\src` | Golems shared source set |
| `mods\golems\src\main` | Main source set |
| `mods\golems\src\main\java` | Java sources |
| `mods\golems\src\main\java\dev` | Java package dev |
| `mods\golems\src\main\java\dev\sinecraft` | Java package dev.sinecraft |
| `mods\golems\src\main\java\dev\sinecraft\companions` | Java package dev.sinecraft.companions |
| `mods\golems\src\main\java\dev\sinecraft\companions\golems` | Java package dev.sinecraft.companions.golems |
| `mods\golems\src\main\resources` | Resources: assets and loader metadata |
| `mods\golems\src\main\resources\assets` | Client assets |
| `mods\golems\src\main\resources\assets\companion_golems` | Assets for namespace companion_golems |
| `mods\golems\src\main\resources\assets\companion_golems\lang` | Localization files |
| `scripts` | Helper scripts for repository maintenance |
