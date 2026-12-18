# rule

Knowledge base: [reference.md](../../../references/code/java/reference.md); template: [template.md](../../../templates/code/java/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

Service, library, and CLI code on Java 21+, covering Maven multi-module and Gradle builds.

- Knowledge base: [reference.md](../../../references/code/java/reference.md)
- Template: [template.md](../../../templates/code/java/template.md)

## Naming and layout

- Source directories mirror package names: `src/main/java/<reverse_domain>/<module>/`, with tests mirrored under `src/test/java/`.
- Package names are all lowercase; classes use `PascalCase`; methods and variables use `camelCase`; constants use `UPPER_SNAKE_CASE`.
- Export packages explicitly when strong encapsulation or `module-info.java` is needed; otherwise keep default package visibility.

## Toolchain

- Pick either Maven or Gradle; align versions across modules with a parent POM or `settings.gradle.kts`.
- Pin the toolchain version (`maven.compiler.release=21` or `java { toolchain { ... } }`).
- Run Checkstyle and SpotBugs in CI; treat the build plugin as the formatting authority.

## Testing

- JUnit 5: `@Test`, `@ParameterizedTest` with `@MethodSource`; name methods `should_<behavior>_when_<condition>`.
- Aggregate assertions with `assertAll`; substitute external dependencies so tests never hit the real network or database.

## Must

- Design domain objects as immutable: `final` fields, defensive copies, `List.copyOf`.
- Extend the closest existing exception type for custom exceptions and always attach a cause; never swallow an exception and return `null`.
- Close resources with try-with-resources; never return a `Stream` across a method boundary.

## Should

- Carry immutable data in `record` types and express finite branches with `sealed` plus pattern matching.
- Return `List.of(...)` or an immutable view from collections, and expose interface types in public signatures.

## Prohibited

- Catching `Exception` and only calling `printStackTrace()`; using exceptions to control normal flow.
- Mutable `public static` fields, and calling overridable methods from a constructor.
