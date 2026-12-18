# rule

Knowledge base: [reference.md](../../../references/code/go/reference.md); template: [template.md](../../../templates/code/go/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

Service, CLI, and shared library code on Go 1.22+, including `cmd/` executables and `internal/` packages.

- Knowledge base: [reference.md](../../../references/code/go/reference.md)
- Template: [template.md](../../../templates/code/go/template.md)

## Naming and layout

- Layout: `cmd/<app>/main.go` only wires things together, business logic lives in `internal/<domain>/`, and only reusable libraries belong in `pkg/`.
- Package names are single lowercase words without underscores; file names are lowercase with underscores; use import aliases only to resolve conflicts.

## Toolchain

- `gofmt` is the single source of formatting; `gofmt -l .` must print nothing in CI.
- Run `go vet ./...` and `golangci-lint run` in CI; run `go mod tidy` before committing `go.mod` / `go.sum`.

## Testing

- Table-driven: `tests := []struct{ name string; in <type>; want <type> }` with `t.Run(tt.name, ...)`.
- Keep `*_test.go` in the same directory as the package under test; call `t.Parallel()` for independent cases and `t.Cleanup` for teardown.

## Must

- Wrap errors with `fmt.Errorf("<context>: %w", err)` so `errors.Is` / `errors.As` chains keep working.
- Pass `context.Context` as the first parameter and thread it all the way down; never store it in a struct field.
- Every goroutine must have an exit path to avoid leaks: `ctx.Done()`, `defer cancel()`, or a closed channel.
- Define interfaces in the consuming package and declare only the methods actually called.

## Should

- Make types usable at their zero value; provide a constructor only when a field must be initialized.
- Accept narrow interfaces such as `io.Reader` / `io.Writer` so tests can inject substitutes.

## Prohibited

- Discarding errors (`_ = f()`) or using `panic` for expected failures.
- Network and channel operations without a timeout; calling `log.Fatal` from library code.
