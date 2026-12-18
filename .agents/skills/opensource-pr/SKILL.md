---
name: opensource-pr
description: Write or update a pull request description from the repository template. Use when creating or changing a pull request.
---

# skill

## When to use

Creating a pull request, updating its description, or turning a batch of local commits into a reviewable change description.

## Inputs

- Branch name, target branch, and commit list
- Linked issue numbers
- The tests and manual verification actually performed

## Steps

1. Follow the template: keep the section order of [pull-request/template.md](../../templates/opensource/pull-request/template.md) without adding or dropping sections.
2. Write the summary: one sentence on what changed and why now; tick the change type (feature / fix / refactor / documentation / build).
3. Link issues: use `Closes #<number>`; when no issue exists, state where the motivation came from and what the impact is.
4. Describe testing: list the commands actually run with their results, including manual verification steps that are not automated.
5. Mark breaking changes: affected configuration, interfaces, data migrations, and upgrade steps, with details delegated to [opensource-release](../opensource-release/SKILL.md).

## References

- Template: [pull-request/template.md](../../templates/opensource/pull-request/template.md)
- Rule: [repo/rule.md](../../rules/opensource/repo/rule.md)
- Reference: [reference.md](../../references/docs/reference.md)
- Skills: [code-pre-push](../code-pre-push/SKILL.md), [opensource-release](../opensource-release/SKILL.md)

## Done criteria

- The description lets someone outside the change reproduce the verification steps
- Breaking changes are visible in the title or the first paragraph
- Linked issues match the scope of the change

## Failure handling

- The change is too large to describe: split it into several pull requests, or write refactoring and behavior change as two paragraphs
- No issue can be linked: state the origin of the problem and the impact in the summary
- A template section does not apply: keep the heading and write "not applicable + reason" instead of deleting it
