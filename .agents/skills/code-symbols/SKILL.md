---
name: code-symbols
description: Reuse existing code by querying the project symbol index before writing a new function, method, class, component, or route. Use when adding code that may already exist.
---

# skill

## When to use

Before implementing a function, method, class, component, type, or API route, and after adding or moving source files so the index stays current.

## Inputs

- The behaviour to implement, named by intent and by likely identifiers
- The language and the directories that may already hold an equivalent
- The MCP tools `symbol_index`, `symbol_search`, `symbol_get`, `symbol_list`, `symbol_stats`, or the CLI form `node scripts/mcp-symbols.mjs`

## Steps

1. Call `symbol_search` with the behaviour keyword, then with the likely identifier; add `kind` and `path` when the search is broad.
2. Inspect each candidate with `symbol_get` and open the source file to confirm behaviour, exports, and side effects.
3. Decide: reuse the symbol, extend it, or create a new one. Record the rejected candidates and the reason in the task row.
4. Implement the chosen path, keeping the change inside the task's declared scope.
5. Update the index with `symbol_index`, or rebuild only the touched roots when the repository is large.
6. Confirm with `symbol_stats` that the touched files and symbol counts are present, and state the result in the reply.

## References

- Requirement: [symbol rule](../../rules/code/symbols/rule.md)
- Rationale and index shape: [symbol knowledge](../../references/code/symbols/reference.md)
- Server and configuration: `scripts/mcp-symbols.mjs` and `.vscode/mcp.json`

## Done criteria

- The search covered both the behaviour and the identifier, and the result is reported
- The change reuses an existing symbol or records why a duplicate is justified
- The index is rebuilt for every modified path

## Failure handling

- An empty index: run `symbol_index` first, then repeat the search; report a genuinely empty result.
- An unavailable MCP server: fall back to the CLI `node scripts/mcp-symbols.mjs search <query>`, and say that the MCP tool was unavailable.
- A suspected miss from lexical extraction: confirm with a text search before concluding the symbol does not exist.
