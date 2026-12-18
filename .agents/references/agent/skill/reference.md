# reference

Rule: [rule.md](../../../rules/agent/skill/rule.md)

## Authoritative sources

- Agent Skills specification, as implemented by Anthropic Claude and GitHub Copilot: a directory per skill, a `SKILL.md` entry file, and YAML frontmatter with `name` and `description`.
- GitHub Copilot documentation on project skills: discovery reads `.github/skills/<name>/SKILL.md` and does not follow deeper nesting.
- Anthropic engineering notes on tool use: a description is a routing signal, so it must state the trigger rather than the topic.
- Diátaxis how-to guides: ordered steps, prerequisites first, one action per step.

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Frontmatter | The leading `---` block carrying `name` and `description` |
| Trigger | The observable condition that makes a skill worth opening |
| Progressive disclosure | Loading only the skill that matches, then only the rules it names |
| Pointer file | A one-line file naming the real skill directory, so no copy exists |
| Category skill | The entry point for a group of task skills |
| Routing signal | The description text an agent reads before deciding to open the file |

## Discovery constraints

| Tool | Location | Depth |
| ---- | ---- | ---- |
| GitHub Copilot | `.github\skills` | One level: `<name>\SKILL.md` |
| Claude | `.claude\skills` | One level: `<name>\SKILL.md` |
| Codex and local agents | `.agents\skills` | Nested, so the canonical tree keeps its categories |

## User-level stores

| Tool | Location | Form |
| ---- | ---- | ---- |
| Shared store | `%USERPROFILE%\.agents\skills\<name>\SKILL.md` | Flat directory, plus `.manifest.json` per skill and `.skill-lock.json` for sources |
| Claude | `%USERPROFILE%\.claude\skills\<name>` | One junction or symbolic link per skill, pointing at the store |
| Copilot | `%USERPROFILE%\.copilot\installed-plugins\<source>\<name>\` | Plugin package: `plugin.json` plus `com.github.copilot\`, enabled through `settings.json` |
| VS Code | User profile | Chat customizations; no skills directory |

A store maintained by an installer trusts its manifest, so a directory added by hand stays outside the record until it is registered.
## Common pitfalls

- `name` disagreeing with the directory, which makes the skill invisible without any error
- A description that names a topic but not a trigger, so the skill is never selected
- Deep nesting kept as the only copy, which Copilot cannot discover
- Pointer files replaced by copies, which then drift from the canonical tree
- Skills that restate rule text, which then drifts from the rule
- One skill covering several tasks, so every reader loads steps they do not need
- Steps without done criteria, leaving completion to judgement

## Recommended ecosystem

- Specifications: Agent Skills frontmatter, `agents.md` conventions
- Validation: a repository script that checks each pointer file and the frontmatter of every skill
- Authoring aids: `skills-ref` tooling, `claude skills` CLI for local inspection
- Complements: MCP servers for tools, `AGENTS.md` for repository-wide instructions
