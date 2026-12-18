# template

## Purpose

Use when adding a public function and error type to `<crate>/src/<module>.rs`.

- Rule: [rule.md](../../../rules/code/rust/rule.md)

## Skeleton

```rust
//! <One-line responsibility of the module>.

use thiserror::Error;

#[derive(Debug, Error)]
pub enum <ErrorType> {
    #[error("<message>: {0}")]
    <Variant>(String),
}

/// <One-line responsibility of the function>.
pub fn <function>(input: &<InputType>) -> Result<<OutputType>, <ErrorType>> {
    let value = <step>.map_err(|e| <ErrorType>::<Variant>(e.to_string()))?;
    Ok(value)
}
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<ErrorType>` | `CamelCase`, named for the failure domain rather than `Error` |
| `<Variant>` | One variant per failure reason; renaming it breaks the API |

## Filling guide

- Each variant carries the minimal context of the triggering error, not a whole `struct`.
- Return `Result` instead of a hybrid that sometimes means `Option` and sometimes an error.
