# reference

- Rule: [rule.md](../../../rules/code/rust/rule.md)

## Authoritative sources

- The Rust Programming Language (ownership and lifetimes chapters)
- The Rust Reference (`unsafe`, type layout)
- Rust API Guidelines (naming and trait conventions)
- The cargo book and the clippy lint list

## Key concepts

| Concept | Key point |
| ---- | ---- |
| Ownership | Each value has a single owner and is dropped when it leaves scope |
| Borrowing | `&T` allows shared reads, `&mut T` is exclusive; no moves while borrowed |
| Lifetimes | Annotate how borrows relate; elision rules infer most cases |
| `Result` | `?` returns `Err` early through a `From` conversion |

- Trait dispatch: generics monomorphize statically; only `dyn Trait` dispatches dynamically, for heterogeneous collections.

## Common pitfalls

- Calling `clone()` to dodge the borrow checker, which hides a design problem and inflates cost.
- Turning recoverable errors into panics with `unwrap()` in library code.
- Holding a `MutexGuard` across `.await`, so the future is not `Send`.
- Reading from a collection while holding `&mut` to it, which triggers a borrow conflict.

## Ecosystem

- Errors: `thiserror` (libraries), `anyhow` (applications)
- Async and serialization: `tokio`, `futures`, `serde`
- Quality: `clippy`, `cargo-deny`, `cargo-nextest`
