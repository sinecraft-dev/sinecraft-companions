# reference

- Rule: [rule.md](../../../rules/code/go/rule.md)

## Authoritative sources

- Effective Go and Go Code Review Comments
- Go Modules Reference (`go.mod` / `go.sum`)
- Standard library documentation: `errors`, `context`, `sync`, `testing`
- `go vet` and `golangci-lint` documentation

## Key concepts

| Concept | Key point |
| ---- | ---- |
| Error wrapping | `%w` builds the chain; `errors.Is` matches and `errors.As` extracts |
| Interface satisfaction | Implicit; interfaces are declared in the consumer package |
| context | Carries cancellation, deadlines, and request-scoped values |
| Internal packages | `internal/` is not importable by outside modules |

- `defer` runs last in, first out; use it to release resources and call `cancel()`.

## Common pitfalls

- Comparing wrapped errors with `==`; only `errors.Is` is correct.
- A goroutine blocked on an unbuffered channel with no one left to exit after `ctx` cancellation.
- Calling `defer` inside a loop, so resources pile up until the function returns.
- Storing `context.Context` in a struct field, which defeats cancellation signals.

## Ecosystem

- Quality: `golangci-lint`, `go vet`, `go test -race`
- Common: `errgroup`, `slog`, `testify`, `httptest`
- Tooling: `staticcheck`, `mockgen`, `go test -cover`
