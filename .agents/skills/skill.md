# skill

Skill index. Skills describe how to work; rules, references, and templates carry the detail.

Layout is flat: `skills\<name>\SKILL.md`. Every task skill carries its category as a name prefix, so the directory listing groups itself and every tool discovers all skills at one level.

## Entry skills

One entry point per rules category. Read one first when the task spans a whole category.

| Skill | Purpose |
| ---- | ---- |
| [workflow](workflow/SKILL.md) | Route a request through the board and the confirmation queue before coding |
| [agent](agent/SKILL.md) | Author rules, references, skills, and templates |
| [project](project/SKILL.md) | Initialise from the template, keep the tables true |
| [docs](docs/SKILL.md) | README, AGENTS, document writing and pairing |
| [opensource](opensource/SKILL.md) | Repository files, releases, licensing |
| [code](code/SKILL.md) | Pick language rules, apply templates, self-check |

## Task skills

One task per skill.

| Skill | Purpose | Category |
| ---- | ---- | ---- |
| [workflow-intake](workflow-intake/SKILL.md) | Record a request and park open questions | Workflow |
| [workflow-requirement](workflow-requirement/SKILL.md) | Turn a new idea into a one-page requirement and pass the necessity gate | Workflow |
| [workflow-confirmation](workflow-confirmation/SKILL.md) | Turn an answered question into a note | Workflow |
| [workflow-concurrency](workflow-concurrency/SKILL.md) | Split into disjoint units and validate once | Workflow |
| [workflow-council](workflow-council/SKILL.md) | Convene evidence-based route decisions with represented interests and recorded ballots | Workflow |
| [agent-notes](agent-notes/SKILL.md) | Record decisions and proposals | Agent layer |
| [project-init](project-init/SKILL.md) | Generate directories and files from the project rules | Project |
| [project-rule-sync](project-rule-sync/SKILL.md) | Regenerate the directory and file tables | Project |
| [docs-review](docs-review/SKILL.md) | Review structure and prose | Documentation |
| [docs-prose-audit](docs-prose-audit/SKILL.md) | Strip leaked reasoning and change narration | Documentation |
| [docs-translate](docs-translate/SKILL.md) | Maintain English and Chinese pairs | Documentation |
| [opensource-pr](opensource-pr/SKILL.md) | Write and update the pull request description | Open source |
| [opensource-release](opensource-release/SKILL.md) | Changelog, version number, upgrade notes | Open source |
| [code-review](code-review/SKILL.md) | Review changes against the rules | Coding |
| [code-pre-push](code-pre-push/SKILL.md) | Choose the smallest check set | Coding |
| [code-simplify](code-simplify/SKILL.md) | Remove dead code and duplication | Coding |
| [code-symbols](code-symbols/SKILL.md) | Query the symbol index to reuse existing code before writing new | Coding |

## Discovery

- `.github\skills` and `.claude\skills` are pointer files carrying `../.agents/skills`; the tools resolve them, so no copy exists.
- A tool that needs a real directory uses a junction or a symbolic link with the same target; `scripts\link-skills.ps1` creates and removes it.
- `.agents\skills` stays the single source of truth.

## Usage

1. Read [workflow](workflow/SKILL.md) first: it decides whether the work may start at all.
2. Match the skill by its description, then read only that skill's `When to use` and `Steps`.
3. Open only the rules and references named in the steps; do not preload a whole layer.
4. Skills give the procedure and rules give the acceptance criteria; on conflict follow the rule and fix the skill.

## Conventions

- Name: lowercase ASCII with hyphens, prefixed by the category; `name` in the frontmatter equals the directory.
- Split a skill when the action differs; add a reference when only the knowledge differs.
- Authoring requirements: [rules\agent\skill\rule.md](../rules/agent/skill/rule.md).
