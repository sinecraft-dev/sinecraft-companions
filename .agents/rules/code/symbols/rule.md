# rule

Knowledge base: [reference.md](../../../references/code/symbols/reference.md)

## Scope

Existing functions, methods, classes, components, types, structures, and API routes in this repository, and the symbol index that makes them queryable before new code is written.

## Query before building

- Before adding a function, method, class, component, type, or route, query the symbol index for the intended behaviour and for the concept's likely names.
- Extend or reuse an existing symbol when it already satisfies the requirement; record why when it does not.
- Search by behaviour as well as by name: a differently named helper may already implement the logic.
- When the requirement genuinely needs a new symbol, state which existing candidates were considered and why they were rejected.

## Index maintenance

- Rebuild the index with `node scripts/mcp-symbols.mjs index` after adding, renaming, moving, or deleting source files.
- Keep the generated store at `.agents/index/symbols.json`; it is derived, never edited by hand, and never committed.
- Scope a rebuild with roots when a repository holds several applications; the default root is the whole repository.
- The index is a lookup aid, not authority: the source file is the fact, and an index entry never overrides the code.

## Limits

- Extraction is lexical, so generated code, macros, and dynamic definitions may be missing; confirm against the source before concluding a symbol does not exist.
- A hit proves the symbol exists, not that it is correct, exported, or used; read the file before reusing it.
- Never index secrets, build output, dependencies, or untracked working state.

## Done criteria

- The symbol index reports the files and symbols touched by the change
- No new function, component, class, or route duplicates an existing one without a recorded reason
- The index is current for every path the change modified

Skill: [code-symbols](../../../skills/code-symbols/SKILL.md). Category: [rule.md](../rule.md).
