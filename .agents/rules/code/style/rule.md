# rule

Companion knowledge base: [style](../../../references/code/style/reference.md); skill: [skill](../../../skills/code/SKILL.md); templates: [templates](../../../templates/code/template.md).

## Scope

All hand-written source code covered by `.agents`, including application code, scripts, tests, and build configuration; generated and third-party code are excluded.

## Naming and layout

- When a language has an official convention, follow it: `MixedCaps` in Go, `snake_case` in Rust and Python, `PascalCase` in C#.
- Use one word per concept across type names, function names, table names, and endpoint paths; never invent synonyms.
- Prefix booleans with `is` / `has` / `can` / `should`, pluralize collections, and use `new` / `create` for factories.
- Ban names that carry no information: `data`, `info`, `temp`, `obj`, `list1`, `handle2`.

## Formatting and imports

- The formatter is the single authority: Prettier / ESLint for JS and TS, ruff / black for Python, gofmt for Go, rustfmt for Rust, clang-format for C++.
- Split imports into three groups separated by blank lines: standard library, third party, this project; sort alphabetically or by tool default within each group.
- Ban wildcard imports and circular dependencies; fix the module boundary instead of hiding a cycle behind a deferred import.

## Size thresholds

| Object | Limit | Action when exceeded |
| ---- | ---- | ---- |
| File | 400 lines | Split into modules by responsibility |
| Function | 40 lines | Extract sub-functions or move logic up a layer |
| Nesting depth | 3 levels | Guard clauses, early returns, extraction |
| Function parameters | 4 | Merge into a configuration object or struct |

A threshold is a signal to review, not a hard failure; when exceeded, justify it during review.

## Directory layout and public API

- Group directories by feature, not by technical type; expose modules only through explicit entry points (`index.ts`, `__init__.py`, `mod.rs`) and never reach across layers into internal files.
- Public APIs follow SemVer: breaking changes bump the major version, new capabilities bump the minor version, fixes bump the patch version.

## Prohibited

- Committing commented-out code and debug output
- Mixing two indentation or quote styles in one repository
- Disabling a rule to pass checks without leaving a note
- Hard-coding absolute paths, machine names, or credentials in source
