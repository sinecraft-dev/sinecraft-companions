# template

## Purpose

Use when adding a service type at `Sources/<ModuleName>/<TypeName>.swift`.

- Rule: [rule.md](../../../rules/code/swift/rule.md)

## Skeleton

```swift
import Foundation

/// <One-line responsibility of the type>.
public struct <TypeName>: Sendable {
    private let <dependency>: <DependencyProtocol>

    public init(<dependency>: <DependencyProtocol>) {
        self.<dependency> = <dependency>
    }

    /// <One-line responsibility of the method>.
    public func <methodName>(_ <parameter>: <ParameterType>) async throws -> <ReturnType> {
        guard <precondition> else { throw <ErrorType>.<variant> }
        return try await <dependency>.<call>(<parameter>)
    }
}
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<TypeName>` | `PascalCase` noun; prefer a `struct` when value semantics fit |
| `<DependencyProtocol>` | A minimal capability protocol that lets tests inject substitutes |

## Filling guide

- Inject dependencies through `init`, keep properties `private let`, and expose no mutable state.
- Throw an error enum on failure paths instead of encoding errors as optionals.
