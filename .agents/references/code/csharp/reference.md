# reference

- Rule: [rule.md](../../../rules/code/csharp/rule.md)

## Authoritative sources

- C# language specification (nullable context, `async` / `await` state machine)
- .NET API documentation (`System.Threading`, `System.Collections.Immutable`)
- .NET analyzers (CAxxxx) and `dotnet format` documentation
- xUnit official documentation

## Key concepts

| Concept | Key point |
| ---- | ---- |
| Nullable context | The compiler distinguishes `string?` from non-nullable `string` |
| Async state machine | The compiler generates continuations after `await`; no thread is held |
| `CancellationToken` | Cooperative cancellation that must be passed down every layer |
| `record` | Value equality semantics; `with` produces a copy |

- An `async Task` method stores exceptions in the task, whereas `async void` throws them straight onto the synchronization context.

## Common pitfalls

- Using `async void` outside event handlers, where exceptions cannot be caught.
- Deadlocking on `.Result` / `.Wait()` when a synchronization context exists.
- Ignoring `CancellationToken`, so expensive work keeps running after the request is cancelled.
- Calling `FirstOrDefault()` without a null check and silencing the nullable warning with `!`.

## Ecosystem

- Testing: xUnit, FluentAssertions, NSubstitute, Testcontainers
- Quality: Roslyn analyzers, StyleCop, `dotnet format`
- Runtime: ASP.NET Core, `Microsoft.Extensions.*`, Serilog
