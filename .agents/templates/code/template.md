# template

Index of coding templates. Rules: [rules](../../rules/code/rule.md); knowledge base: [references](../../references/code/reference.md).

## Shared templates

| Artifact | Link | Covers |
| ---- | ---- | ---- |
| Comments | [link](comment/template.md) | Documentation comments per language, inline why-comments, TODO/FIXME declarations |
| Scripts | [link](script/template.md) | Helper and validator script skeleton with summary and exit codes |

## Language templates

Each template has three skeletons: module skeleton (directories and entry points), component or class skeleton (primary abstractions), and test skeleton (named after the unit under test).

| Language | Link | Component or class skeleton | Test skeleton |
| ---- | ---- | ---- | ---- |
| typescript | [link](typescript/template.md) | Types + functions / classes | Vitest |
| javascript | [link](javascript/template.md) | Module + explicit exports | Vitest |
| python | [link](python/template.md) | Module + classes / functions | pytest |
| go | [link](go/template.md) | package + struct | `testing` |
| rust | [link](rust/template.md) | mod + struct + impl | `#[test]` |
| csharp | [link](csharp/template.md) | namespace + class | xUnit |
| java | [link](java/template.md) | package + class | JUnit 5 |
| kotlin | [link](kotlin/template.md) | package + class / sealed | JUnit 5 |
| swift | [link](swift/template.md) | module + struct / class | XCTest |
| cpp | [link](cpp/template.md) | header + source | GoogleTest |
| css | [link](css/template.md) | Layered files + design tokens | Visual regression |
| html | [link](html/template.md) | Semantic page skeleton | Accessibility checks |
| vue | [link](vue/template.md) | SFC + composable | Vitest |
| react | [link](react/template.md) | Component + Hook | Testing Library |

## Placeholders

- Replace angle-bracket placeholders (`<Name>`, `<module>`, `<Verb>`) before committing.
- Replace example cases in the test skeleton with real assertions; never keep tautological cases.
- Delete sections that do not apply instead of leaving empty implementations and leftover comments.
