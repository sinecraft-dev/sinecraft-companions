# rule

Knowledge base: [reference.md](../../../references/agent/skill/reference.md)

## Scope

Every `SKILL.md` under `.agents\skills`, the layout of the skill tree, and the category assignment of a skill.

## One task per file

- One skill covers one task: a reader either needs the whole procedure or none of it.
- Split when the action differs; when only the subject differs, extend the existing skill and add a reference instead.
- A skill that grows past two screens is several tasks wearing one name.

## Layout

```
skills\<name>\SKILL.md
```

- The tree is flat: every tool discovers `<name>\SKILL.md` one level deep, and a nested tree hides skills from discovery.
- The category is a name prefix, one of `agent-`, `project-`, `docs-`, `opensource-`, `code-`, `ui-`, `workflow-`, so the listing groups itself.
- A category entry skill uses the bare category name, for example `docs\SKILL.md`; a task skill carries the prefix, for example `docs-review\SKILL.md`.
- A task skill cites the category whose rules it mostly uses; never name a bucket after a stage of the session.
- Directory and file names use lowercase ASCII with hyphens.

## Frontmatter

- The file starts with a --- block holding exactly two keys: `name` and `description`.
- `name` equals the containing directory name; a mismatch hides the skill from discovery.
- `description` states what the skill does and then `Use when ...` with the observable trigger, because the description is the only text an agent reads before deciding to open the file.
- The description stays on one line and under two hundred characters.

## Structure

1. `# skill` as the only H1, after the frontmatter
2. `## When to use`
3. `## Inputs`
4. `## Steps`
5. `## References`
6. `## Done criteria`
7. `## Failure handling`

## Wording

- Steps are numbered, in execution order, one action each, written as imperatives.
- Every step names the artifact it produces or the file it reads, linked relatively.
- Requirements are cited, never copied: a rule is linked by path and its content stays in the rule.
- `## Done criteria` names the command or the observable state that proves completion.
- `## Failure handling` covers the realistic dead ends, one line each.

## Scope of installation

- Rules, references, and templates live in the repository only; no user-level location exists for them.
- A skill lives in the repository by default.
- A user-level install places the skill at `%USERPROFILE%\.agents\skills\<name>\SKILL.md`, registers it in the store manifest, and links it into each tool that needs it.
- The repository copy is the source of truth: on disagreement, the repository wins and the user-level copy is replaced.
## Discovery

- `.github\skills` and `.claude\skills` are committed as pointer files carrying `../.agents/skills`, so no copy of a skill exists anywhere.
- A tool that needs a real directory gets one from `scripts\link-skills.ps1`, which creates a junction on Windows and a symbolic link elsewhere; `-Restore` writes the pointer files back.
- A copy of a skill outside `.agents\skills` is prohibited: a copy drifts, a pointer cannot.
- Registry and index: `skills\skill.md` lists every skill with its category.

Category index: [rule.md](../rule.md). Skill entry point: [skills\agent\SKILL.md](../../../skills/agent/SKILL.md).
