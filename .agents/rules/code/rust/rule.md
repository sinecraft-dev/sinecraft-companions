# rule

Knowledge base: [reference.md](../../../references/code/rust/reference.md); template: [template.md](../../../templates/code/rust/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

Binaries, libraries, and workspace member crates on Rust 2021+.

- Knowledge base: [reference.md](../../../references/code/rust/reference.md)
- Template: [template.md](../../../templates/code/rust/template.md)

## Naming and layout

- Directory names use kebab-case (`my-service`); the crate name uses the underscored form (`my_service`).
- Module files are `snake_case.rs`; types and traits use `CamelCase`; constants use `SCREAMING_SNAKE_CASE`.
- Use a cargo workspace for multiple crates: the root `Cargo.toml` lists `members` and shares `[workspace.dependencies]`.

## Toolchain

- Run `cargo fmt --all --check` and `cargo clippy --all-targets -- -D warnings` in CI.
- Centralize dependency versions in the workspace and reference them from members with `<crate>.workspace = true`.

## Testing

- Put unit tests in a same-file `#[cfg(test)] mod tests`; put integration tests in `tests/` and write them against the public API.
- Use `cargo test --all-features`; documentation examples are doctests and must compile and run.

## Must

- Represent failures with `Result<T, E>` and propagate them with `?`; never use `panic!` for recoverable failures.
- Give every `unsafe` block a `// SAFETY:` comment stating its preconditions, and wrap it in the smallest safe interface.
- Implement `std::error::Error` for public error types; use `thiserror` in libraries and `anyhow` in applications.

## Should

- Prefer borrowed parameters (`&str`, `&[T]`) and take `String` / `Vec<T>` only when ownership is required.
- Use newtypes to encode invariants and mark important return values with `#[must_use]`.

## Prohibited

- `unwrap()` / `expect()` in library code; use `?` or an explicit `match` instead.
- Using `clone()` to hide borrow conflicts, and `static mut` for global mutable state.
