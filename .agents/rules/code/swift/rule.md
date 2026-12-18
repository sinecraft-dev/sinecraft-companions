# rule

Knowledge base: [reference.md](../../../references/code/swift/reference.md); template: [template.md](../../../templates/code/swift/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

Apple platform applications and cross-platform Swift packages on Swift 5.9+, with dependencies managed by SwiftPM.

- Knowledge base: [reference.md](../../../references/code/swift/reference.md)
- Template: [template.md](../../../templates/code/swift/template.md)

## Naming and layout

- SwiftPM layout: `Sources/<ModuleName>/`, `Tests/<ModuleName>Tests/`, with `Package.swift` as the manifest.
- Types use `PascalCase`; methods and properties use `camelCase`; protocols are named after capabilities (`-able` / `-ing`).
- Give each process one executable target, and keep UI and business layers in separate targets.

## Toolchain

- `swift build` / `swift test` are the baseline; for multiple platforms state the target explicitly with `--triple` or an Xcode scheme.
- Run SwiftLint (or `swift-format`) in CI and commit `.swiftlint.yml` to the repository.

## Testing

- XCTest: `func test<Behavior>_<Condition>_<Expected>()`; mark async cases `async throws`.
- Inject substitutes for external resources through protocols; never depend on the real network or clock, and make time injectable.

## Must

- Prefer value types (`struct` / `enum`) for data models and use `class` only when identity or inheritance is required.
- Use `async` / `await` for asynchronous work; isolate mutable shared state in an `actor` and pass only `Sendable` values across actors.
- Unwrap optionals early with `guard let` / `if let`; never force unwrap with `!`.

## Should

- Express failures with `throws` and `Error` enums; use `Result` only for APIs that must carry success or failure as a value.
- Mark public API `public` with documentation comments, and declare `Sendable` explicitly on types that cross modules.

## Prohibited

- `try!`, `as!`, and implicitly unwrapped optionals (`var x: T!`) in production code.
- Capturing `self` strongly inside `Task {}` and creating a retain cycle without `[weak self]`.
