---
name: docs
description: Write, restructure, and pair repository documentation. Use when adding or editing README, AGENTS, or docs content.
---

# skill

## When to use

Creating or modifying any document: README, `AGENTS.md`, documents under `docs\`, or the Chinese counterpart of a README.

## Inputs

- Target file paths and the document type of each
- The related code or structural change, when the document describes behavior

## Steps

1. Classify the artifact: README, `AGENTS.md`, plain document, or template output.
2. Read the governing rule: `rules\docs\{readme,agents,writing,template}\rule.md`.
3. Check the knowledge base for wording and external conventions (links below).
4. Build the structure: one H1, then the switcher line only for README, then body sections; never skip a heading level.
5. Write the body: present tense, active voice, single source of truth, links instead of copies.
6. Handle language: English for every file; for a README, write the pair together and keep the switcher and structure aligned.
7. Run `pwsh scripts/check-docs.ps1`, then commit.

## References

- Rules: [docs/rule.md](../../rules/docs/rule.md), [lifecycle](../../rules/docs/lifecycle/rule.md), [design](../../rules/docs/design/rule.md), [maintenance](../../rules/docs/maintenance/rule.md)
- Knowledge base: [reference.md](../../references/docs/reference.md)
- Templates: [template.md](../../templates/docs/template.md)

## Done criteria

- Structure matches the governing rule, and every README pair is complete with a correct switcher
- Every relative link resolves
- No placeholder, `todo`, or annotation remains
- Only ASCII English directory and file names are used

## Failure handling

- Missing language policy for a new artifact: keep it English-only and record the decision in the rule, not in the document
- Rule and knowledge base disagree: follow the rule and raise an issue to correct the knowledge base
- Document type is unclear: split it into two documents, each serving one type
- Template does not fit the artifact: stop using it, fix the template first, then write
