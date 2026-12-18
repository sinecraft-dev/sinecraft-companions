# reference

Corresponding rule: [style](../../../rules/code/style/rule.md).

## Authoritative sources

- Google Style Guides (C++, Java, Python, TypeScript, Shell): the source of truth for naming and structure
- Effective Go and Go Code Review Comments: Go conventions and review consensus
- Rust API Guidelines, rustfmt configuration, .NET coding conventions
- Kotlin Coding Conventions, Swift API Design Guidelines
- Airbnb JavaScript / TypeScript Style Guide
- EditorConfig specification and the official documentation for Prettier, ESLint, ruff, black, gofmt, rustfmt, and clang-format

## Naming convention differences

| Language | Types | Functions / methods | Constants | Files |
| ---- | ---- | ---- | ---- | ---- |
| TypeScript | `PascalCase` | `camelCase` | `UPPER_SNAKE` | `kebab-case.ts` |
| Python | `PascalCase` | `snake_case` | `UPPER_SNAKE` | `snake_case.py` |
| Go | `MixedCaps` | `MixedCaps` (exported names start uppercase) | `MixedCaps` | `snake_case.go` |
| Rust | `PascalCase` | `snake_case` | `SCREAMING_SNAKE` | `snake_case.rs` |
| C# | `PascalCase` | `PascalCase` | `PascalCase` | `PascalCase.cs` |
| Java | `PascalCase` | `camelCase` | `UPPER_SNAKE` | `PascalCase.java` |
| Kotlin | `PascalCase` | `camelCase` | `UPPER_SNAKE` | `PascalCase.kt` |
| Swift | `PascalCase` | `camelCase` | `camelCase` | `PascalCase.swift` |
| C++ | `PascalCase` or `snake_case` (one per project) | Same as types | `k` prefix or `UPPER_SNAKE` | `snake_case.cpp` |
| CSS | not applicable | not applicable | Custom properties `--kebab-case` | `kebab-case.css` |

Pick one option per project and pin it in configuration; when porting across languages, rewrite naming for the target language instead of keeping the source style.

## Common pitfalls

- Inconsistent abbreviation casing: `HTTPServer` and `HttpServer` mixed in one codebase
- Names that contradict the type: `userList` that actually holds a `Map`
- `manager`, `helper`, and `util` turning into junk drawers
- Compensating for a bad name with a comment
- A formatter and a hand-written style coexisting, producing meaningless diffs

## Ecosystem

- Pre-commit hooks: husky + lint-staged, pre-commit, lefthook
- EditorConfig plus the official formatter plugin for each language
- Run in `--check` mode in CI and block on failure
- Start from a recommended preset and override per directory over time
