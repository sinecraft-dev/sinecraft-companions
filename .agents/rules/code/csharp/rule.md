# rule

Knowledge base: [reference.md](../../../references/code/csharp/reference.md); template: [template.md](../../../templates/code/csharp/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

Service, library, CLI, and desktop projects on .NET 8+, including `src/` and `tests/`.

- Knowledge base: [reference.md](../../../references/code/csharp/reference.md)
- Template: [template.md](../../../templates/code/csharp/template.md)

## Naming and layout

- Keep the solution `*.sln` at the repository root; projects live in `src/<Product>.<Module>/` and tests in `tests/<Product>.<Module>.Tests/`.
- Project names and namespaces use `PascalCase`; interfaces take an `I` prefix; async methods end with `Async`.
- Centralize shared build configuration in `Directory.Build.props` instead of repeating it in each csproj.

## Toolchain

- Use `dotnet format` for formatting; `.editorconfig` defines style and diagnostic severities.
- Enable `<Nullable>enable</Nullable>` and `<TreatWarningsAsErrors>true</TreatWarningsAsErrors>` in the csproj.

## Testing

- xUnit: `[Fact]`, `[Theory]` with `[InlineData]`; name tests `<Method>_<State>_<Expected>`.
- Async tests return `Task`; substitute external dependencies with interface doubles so tests never hit the real network or database.

## Must

- Enable nullable reference types; guard boundaries with `ArgumentNullException.ThrowIfNull` and never return `null` when you can avoid it.
- Async APIs accept and forward a `CancellationToken`; library code uses `ConfigureAwait(false)`.
- Types that own resources implement `IDisposable` / `IAsyncDisposable` and are wrapped in `using` / `await using`.

## Should

- Model immutable data with `record` / `record struct` and return `IReadOnlyList<T>` from collections.
- Log through structured `ILogger<T>` templates rather than concatenating strings.

## Prohibited

- `async void` (except for event handlers) and `.Result` / `.Wait()` blocking async flows.
- Empty `catch` blocks that swallow exceptions, or catching `Exception` without logging and rethrowing.
