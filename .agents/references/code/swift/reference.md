# reference

- Rule: [rule.md](../../../rules/code/swift/rule.md)

## Authoritative sources

- The Swift Programming Language (concurrency, ownership, and protocols chapters)
- Swift API Design Guidelines (naming and documentation comments)
- SwiftPM official documentation (`Package.swift`, target layout)
- The SwiftLint rule directory; XCTest documentation

## Key concepts

| Concept | Key point |
| ---- | ---- |
| Value semantics | Assigning a `struct` / `enum` copies it; the standard library optimizes with copy-on-write |
| Structured concurrency | `async let` and `TaskGroup` cancel with the parent task |
| actor | A reference type that isolates state; crossing actors requires `await` |
| `Sendable` | The constraint for types that can safely cross concurrency domains |

- Protocol extensions supply default implementations, so avoid introducing base classes just for reuse.

## Common pitfalls

- Using a `class` for pure data, which degrades equality to reference comparison.
- Implicitly capturing `self` strongly inside `Task { }`, causing a memory leak.
- Updating UI outside `MainActor`, which triggers runtime concurrency warnings.
- Overusing `!` and turning recoverable optionals into crashes.

## Ecosystem

- Testing: XCTest, `swift-testing`, Quick/Nimble (existing projects)
- Quality: SwiftLint, `swift-format`, `-strict-concurrency=complete`
- Runtime: SwiftUI, Combine / AsyncSequence, `swift-log`
