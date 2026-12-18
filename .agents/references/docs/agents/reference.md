# reference

Rule: [rule.md](../../../rules/docs/agents/rule.md)

## Authoritative sources

- agents.md: shared conventions for `AGENTS.md` and the tools that read it
- GitHub Docs: Copilot custom instructions (`copilot-instructions.md`)
- VS Code Docs: custom instructions and the `applyTo` scope

## Key points

- `AGENTS.md` is persistent context for coding agents, not a tutorial for humans
- The root file governs global behavior; files lower in the tree govern their subtree
- Rules near the top are the most stable; volatile material belongs in linked documents
- Several tools reuse one ruleset through pointer files, so no copy can drift

## Common pitfalls

- Moving whole README sections into `AGENTS.md`
- Rules without a pass criterion ("write elegant code")
- Root and module rules that conflict with no stated precedence
- A subdirectory `AGENTS.md` that repeats root rules and creates a second maintenance point
- Pointer files written as absolute paths that break when the repository moves
- Keeping a translated `AGENTS.md` next to the English file, which splits the source of truth

## Ecosystem

- `CLAUDE.md` (Claude Code)
- `.github\copilot-instructions.md` (GitHub Copilot)
- `.github\instructions\*.instructions.md` (VS Code, frontmatter `applyTo`)
- `.claude\skills` and `.github\skills` (pointer files carrying `../.agents/skills`)
