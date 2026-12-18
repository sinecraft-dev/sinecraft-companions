# template

## Purpose

Use when adding an exported function with an error path to `internal/<domain>/<file>.go`.

- Rule: [rule.md](../../../rules/code/go/rule.md)

## Skeleton

```go
package <package>

import (
	"context"
	"fmt"
)

// <function> <one-line responsibility>.
func <function>(ctx context.Context, in <input_type>) (<output_type>, error) {
	if in == nil {
		return nil, fmt.Errorf("<operation>: input is nil")
	}
	if err := ctx.Err(); err != nil {
		return nil, fmt.Errorf("<operation>: %w", err)
	}
	return <result>, nil
}
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<package>` | Lowercase word matching the directory name |
| `<function>` | Starts with a verb; exported names start with an uppercase letter |

## Filling guide

- Error messages are lowercase with no trailing punctuation; always return the result first and `error` last.
