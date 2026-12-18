# template

## Purpose

Use when adding a `sealed` result type and a suspend function to `<module>/<file>.kt`.

- Rule: [rule.md](../../../rules/code/kotlin/rule.md)

## Skeleton

```kotlin
package <reverse_domain>.<module>

/** <One-line responsibility of the type>. */
sealed interface <ResultType> {
    data class <SuccessVariant>(val value: <ValueType>) : <ResultType>
    data class <FailureVariant>(val reason: String, val cause: Throwable? = null) : <ResultType>
}

/** <One-line responsibility of the function>. */
suspend fun <function>(input: <InputType>): <ResultType> = coroutineScope {
    require(input != null) { "input must not be null" }
    <ResultType>.<SuccessVariant>(<value>)
}
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<ResultType>` | `sealed interface` name expressing a finite result set |
| `<FailureVariant>` | One variant per failure reason; do not pile everything into a generic `Error` |

## Filling guide

- Handle results with an exhaustive `when` and no `else` fallback.
- Do not escape to `GlobalScope` inside a suspend function; aggregate awaiting through `coroutineScope`.
