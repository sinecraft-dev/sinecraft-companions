# reference

- Rule: [rule.md](../../../rules/code/kotlin/rule.md)

## Authoritative sources

- Kotlin official documentation (null safety, coroutines, `sealed` types)
- Kotlin Coding Conventions
- The `kotlinx.coroutines` guide and `TestScope` documentation
- Gradle Kotlin DSL and detekt / ktlint documentation

## Key concepts

| Concept | Key point |
| ---- | ---- |
| Null safety | The type system separates `T` from `T?`; `?.` / `?:` provide safe access |
| Structured concurrency | Child coroutines cancel with the parent scope; exceptions propagate through the `Job` hierarchy |
| Suspend functions | `suspend` does not block a thread, is cancellable, and can only run inside a coroutine |
| `sealed` | Branch sets are closed, so `when` can check exhaustiveness |

- `Flow` is cold and only runs on `collect`; use `SharedFlow` / `StateFlow` for hot sharing.

## Common pitfalls

- `!!` turns a compile-time-checkable null into a runtime crash.
- Using `GlobalScope` detaches work from the lifecycle, so tests cannot await it.
- Continuing to use `Dispatchers.Main` context objects inside `withContext(Dispatchers.IO)`.
- Putting a mutable collection in a `data class`, where `copy` still shares the same instance.

## Ecosystem

- Testing: JUnit 5, `kotlin.test`, `kotlinx-coroutines-test`, Kotest
- Quality: detekt, ktlint, `explicitApi` mode
- Runtime: Ktor, Spring Boot Kotlin, kotlinx.serialization
