# reference

Rule: [rule.md](../../../rules/code/symbols/rule.md)

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Symbol | A named unit a caller can reach: function, method, class, component, type, struct, interface, enum, or route |
| Index | A derived JSON store at `.agents/index/symbols.json`, rebuilt from source and never authoritative |
| Lexical extraction | Pattern matching over source lines; fast and language-agnostic, but blind to macros and dynamic definitions |
| Query | A name or behaviour search that returns candidate symbols with path, line, kind, and signature |
| Reuse | Calling an existing symbol instead of writing a second implementation of the same behaviour |

## Why query first

Duplication is cheaper to prevent than to remove: two helpers with drifting behaviour force every caller to choose, and a later fix lands in only one of them. A name search alone misses a differently named equivalent, so search by behaviour and by the domain term as well.

## Index shape

```json
{
  "meta": { "generatedAt": "<iso time>", "roots": ["."], "files": 0, "symbols": 0 },
  "symbols": [
    { "id": "src/app.ts#loadUser@42", "name": "loadUser", "kind": "function",
      "path": "src/app.ts", "line": 42, "container": null, "signature": "export function loadUser(id) {", "lang": "typescript" }
  ]
}
```

`id` is `<path>#<name>@<line>`; `container` names the owning class for a method.

## Supported kinds

| Kind | Source |
| ---- | ---- |
| `function`, `method` | Function declarations, arrow-function constants, class methods |
| `class`, `component` | Classes; a capitalized function or class in a UI file is a component |
| `interface`, `type`, `enum`, `struct`, `trait` | Type declarations |
| `route` | Express-style, FastAPI, and Spring mapping annotations |

## Common pitfalls

- Treating a stale index as current: rebuild after any source change before relying on a negative result.
- Searching only for the exact new name, then concluding nothing similar exists.
- Reusing a symbol across a module boundary without checking its export and side effects.
- Committing `.agents/index/symbols.json`, which turns a derived artifact into a merge conflict.

## Recommended ecosystem

- The MCP server in `scripts/mcp-symbols.mjs` exposes `symbol_index`, `symbol_search`, `symbol_get`, `symbol_list`, and `symbol_stats`.
- Editor and language-server symbol search remain the semantic complement; the index is the repository-wide, agent-callable cache.
