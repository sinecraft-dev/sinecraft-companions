---
name: docs-review
description: Review documentation for structure, single source of truth, links, and pairing. Use when documents enter review.
---

# skill

## When to use

Documentation enters review, or a change touches README files, `AGENTS.md`, `docs\`, or paired bilingual files.

## Inputs

- The list of changed documents and their diffs
- The related code or structural changes

## Steps

1. Classify the document: README / AGENTS / ordinary document / template output; the type determines which rule set applies.
2. Check for a single source of truth: whether the same fact appears in several places; replace it with a link to the unique source, or delete it.
3. Check links and citations: relative paths resolve, anchors exist, and targets are the current version.
4. Check structure and expression: a single H1, no skipped heading levels, present tense and active voice, the sentence mode required for the file type, and no reasoning leakage (hand off to [docs-prose-audit](../docs-prose-audit/SKILL.md)). Prohibited phrasing and concision limits come from [wording/rule.md](../../rules/docs/wording/rule.md).
5. Check the bilingual pair: paired files, mutual cross-reference, and aligned structure; a missing side is blocking.
6. Report findings: list blocking items (must change) and suggested items (may change) separately, each with file and line number.

## References

- Rules: [docs/rule.md](../../rules/docs/rule.md), [writing/rule.md](../../rules/docs/writing/rule.md), [wording/rule.md](../../rules/docs/wording/rule.md)
- Reference: [reference.md](../../references/docs/reference.md)
- Template: [template.md](../../templates/docs/template.md)
- Skills: [docs-translate](../docs-translate/SKILL.md), [docs-prose-audit](../docs-prose-audit/SKILL.md)

## Done criteria

- Every finding locates a file and a line
- Blocking items are zero before merge
- Dimensions that found nothing still state that they were checked

## Failure handling

- The type is hard to classify: review against the stricter rule set and recommend splitting the document
- A rule and a reference conflict: follow the rule and open an issue to fix the reference
- The point is only a style preference: downgrade it to a suggested item and do not block the merge
