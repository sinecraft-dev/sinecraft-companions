# rule

Entry point for coding rules. Six foundational topics constrain every language and framework; language rules only add differences and never restate the foundational topics.

| Topic | Link | Scope |
| ---- | ---- | ---- |
| Style | [link](style/rule.md) | Naming, formatting, imports, size thresholds, directory layout |
| Module | [link](module/rule.md) | Boundary declaration, dependency direction, cycles, shared code, build units |
| Quality | [link](quality/rule.md) | Error handling, boundary validation, timeouts and concurrency, logging, side effects, dependencies |
| Comments | [link](comment/rule.md) | Write why only, documentation comment elements, TODO ownership, prohibitions |
| Testing | [link](test/rule.md) | Layers, naming, isolation, failing test first for defects |
| Scripts | [link](script/rule.md) | Script shape, exit codes, ASCII output, blast radius, registration |
| Symbols | [Symbols](symbols/rule.md) | Query the symbol index before adding a function, component, class, or route |

Each rule has a companion knowledge base at `references\code\<topic>\reference.md`, the skill entry at `skills\code\SKILL.md`, and the template index at `templates\code\template.md`.

## Language matrix

| Language | Link | Focus |
| ---- | ---- | ---- |
| typescript | [link](typescript/rule.md) | Strict mode, `unknown` over `any`, type narrowing, ESM and build output |
| javascript | [link](javascript/rule.md) | ESM / CJS boundaries, async errors, `===`, optional chaining, compatibility targets |
| python | [link](python/rule.md) | Type annotations, virtual environments and lock files, ruff / mypy, package layout |
| go | [link](go/rule.md) | `%w` error wrapping, package layout, consumer-defined interfaces, goroutines and context |
| rust | [link](rust/rule.md) | Ownership and borrowing, `Result` propagation, clippy, cargo workspaces, unsafe boundaries |
| csharp | [link](csharp/rule.md) | Nullable reference types, async with `CancellationToken`, analyzers |
| java | [link](java/rule.md) | Packages and modules, JUnit 5, Maven / Gradle, immutable objects |
| kotlin | [link](kotlin/rule.md) | Null safety, structured concurrency with coroutines, Gradle KTS, sealed types |
| swift | [link](swift/rule.md) | SwiftPM, value types first, async / await with actors |
| cpp | [link](cpp/rule.md) | RAII, smart pointers, CMake, header boundaries, sanitizers |
| css | [link](css/rule.md) | Cascade and specificity, BEM / utilities, design tokens, avoid `!important` |
| html | [link](html/rule.md) | Semantic elements, label association, `alt` and ARIA, document structure |
| vue | [link](vue/rule.md) | SFC and `<script setup>`, Composition API, explicit props and emits |
| react | [link](react/rule.md) | Function components and Hooks rules, dependency arrays, minimal state, presentational and container split |

## Frontend specifics

Read `html`, `css`, `javascript`, `typescript`, `vue`, and `react` as three layers — language, then framework, then tooling — without changing rule ownership:

- Language layer: syntax, types, error model; recorded in the corresponding language rule.
- Framework layer: component model, state and rendering conventions; recorded in the `vue` and `react` rules.
- Tooling layer: build configuration, artifacts, target browsers; recorded in the build sections of `javascript` and `typescript`.

## Pending expansion

`scss`, `less`, `tailwind`, `next`, `nuxt`, `vite`. When expanding, follow the rule + knowledge base + template triad and register the new entry back in this index.
