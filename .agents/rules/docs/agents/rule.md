# rule

Knowledge base: [reference.md](../../../references/docs/agents/reference.md)

## Scope

`AGENTS.md` files in the repository root, in module top-level directories, and in subdirectories that carry subtree-specific rules.

## Placement

| Layer | Path | Requirement |
| ---- | ---- | ---- |
| Root | `AGENTS.md` | Required |
| Module | `<module>\AGENTS.md` | Required |
| Subtree | `<module>\<subdirectory>\AGENTS.md` | Optional; only when subtree-specific rules exist |
| Agent root | `.agents\AGENTS.md` | Required; the conventions shared by every layer |
| Agent layer | `.agents\<layer>\AGENTS.md` | Required for `rules`, `references`, `skills`, `templates`, `queue` |

Exempt directories: `.claude`, `.vscode`, and the configuration subtrees of `.github`. `.agents` carries its own root file and one file per layer, and no module `README.md`.

## Layer responsibilities

- **Root**: rules that span modules and must be known in every session. One to three lines each, linked to the document that owns the rule.
- **Agent root**: which directory holds what, how the layers rank, and the shared writing rules; it links each layer's entry file.
- **Agent layer**: local conventions for that directory only; inherit the rest from the agent root.
- **Module**: rules for this module only. Do not repeat root rules or rule other modules.
- **Subtree**: local conventions for that subtree only; inherit everything else from the layers above.

## Structure

1. `H1` title
2. Scope (one sentence naming the directories this file governs)
3. Rule list (grouped by topic, imperative sentences)
4. Common commands (build, test, lint)
5. Links to related documents

## Content

- Rules must be decidable: state must, should, and must not explicitly
- Give every rule an owning link; do not expand tutorials inside `AGENTS.md`
- Format commands and paths as code
- When content conflicts with `.agents\rules`, `.agents\rules` wins; fix `AGENTS.md` in the same change

## Pointer files

| File | Content | Points to |
| ---- | ---- | ---- |
| `CLAUDE.md` | `AGENTS.md` | Root AGENTS |
| `.github\instructions` | `../.agents/rules` | Rules directory |
| `.claude\skills` | `../.agents/skills` | Skills directory (Claude) |

A pointer file holds a single relative path and no body text. `.github\skills` and `.claude\skills` carry `../.agents/skills`; the skill tree is flat, so the pointer exposes every skill at the depth the tools read.

## Prohibited

- Tutorials, design notes, and decision records inside `AGENTS.md`
- Copying body text from `docs\`
- The same rule in both the root and a module file (duplication becomes a conflict source)
- Language switcher lines or links to a translated counterpart; `AGENTS.md` is English-only
