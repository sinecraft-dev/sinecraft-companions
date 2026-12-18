# template

Rule: [comment/rule.md](../../../rules/code/comment/rule.md)

## Purpose

Comment and documentation-comment skeletons for every language in the matrix. Use the block that matches the language, then delete the rest.

## When to write a comment

| Situation | Comment |
| ---- | ---- |
| Public export | Documentation comment, full contract |
| Non-obvious trade-off | Inline why-comment, one to three lines |
| Upstream defect workaround | Inline comment with the issue reference and the removal condition |
| Business rule origin | Inline comment naming the policy, not the ticket |
| Deferred work | `TODO(owner): action - condition to remove` |
| Known defect | `FIXME(owner): symptom - trigger` |

Everything else stays uncommented; rename or extract instead.

## Public API skeletons

```ts
/** One sentence stating what it does. */
export function name(param: Param): Result
```

```py
def name(param: Param) -> Result:
    """One sentence stating what it does."""
```

```go
// Name one sentence stating what it does.
func Name(param Param) Result
```

```rust
/// One sentence stating what it does.
pub fn name(param: Param) -> Result
```

```csharp
/// <summary>One sentence stating what it does.</summary>
public Result Name(Param param)
```

```java
/** One sentence stating what it does. */
public Result name(Param param)
```

```kotlin
/** One sentence stating what it does. */
fun name(param: Param): Result
```

```swift
/// One sentence stating what it does.
func name(_ param: Param) -> Result
```

```cpp
/// One sentence stating what it does.
Result Name(Param param);
```

## Structural comments

```css
/* Section: layout */
```

```html
<!-- Region: navigation -->
```

```vue
<!-- Props: label, disabled -->
```

## Contract fields

Every public documentation comment covers, in this order: purpose, parameters with constraints, return value, thrown errors, side effects, minimal example. Omit a field only when it does not exist.

## Declarations

```text
TODO(owner): action - remove when <condition>
FIXME(owner): symptom - reproduce with <condition>
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<condition>` | The condition that makes the comment removable |
| `owner` | GitHub handle or team that owns the follow-up |

## Filling guide

- Write the summary sentence first; it is the only part tooling indexes.
- State constraints as facts: "returns null when the key is absent", not "handles missing keys".
- Keep one blank line between the summary and the detail block.
- Delete the language blocks that do not apply; do not leave empty comments.
