# rule

Knowledge base: [reference.md](../../../references/code/kotlin/reference.md); template: [template.md](../../../templates/code/kotlin/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

Server, Android, and multiplatform modules on Kotlin 2.0+, built with `build.gradle.kts`.

- Knowledge base: [reference.md](../../../references/code/kotlin/reference.md)
- Template: [template.md](../../../templates/code/kotlin/template.md)

## Naming and layout

- Sources live in `src/main/kotlin/<reverse_domain>/<module>/`; split by feature rather than by layer.
- Package names are all lowercase; classes and objects use `PascalCase`; functions and properties use `camelCase`; constants use `UPPER_SNAKE_CASE`.
- Declare modules with `include` in `settings.gradle.kts` and move shared configuration into convention plugins.

## Toolchain

- Align the Kotlin and JDK versions through the toolchain, and centralize dependency versions in `libs.versions.toml`.
- Run `detekt` and `ktlint` in CI; `ktlintFormat` is the formatting authority.

## Testing

- Use JUnit 5 or `kotlin.test`; drive coroutine tests with `runTest` and `TestDispatcher` for virtual time.
- Name tests `` `<behavior> when <condition>` `` and keep the readable spaces with backticks.

## Must

- Be explicit about null safety: use `?` only on nullable types and never `!!`; guard boundaries with `requireNotNull` / `require` that carry a message.
- Start coroutines only inside structured concurrency scopes (`coroutineScope`, `supervisorScope`, `viewModelScope`) and let cancellation propagate.
- Carry data in `data class` and express finite branches with `sealed interface` plus exhaustive `when`.

## Should

- Default to `val` and immutable collections; keep mutable state behind a single owner.
- Never block threads in suspend functions; move IO to `Dispatchers.IO` and inject dispatchers explicitly.

## Prohibited

- `GlobalScope.launch` and `runBlocking` on production code paths.
- Using `!!` or platform types (`String!`) to bypass null safety, and mutable `companion object` global state.
