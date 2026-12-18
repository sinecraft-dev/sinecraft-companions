---
name: docs-translate
description: Maintain English and Chinese document pairs - switchers, structure alignment, terminology. Use when editing paired documents.
---

# skill

## When to use

A paired bilingual document is added or changed, or the two sides disagree on structure or links.

## Inputs

- Source file path and target language
- The existing glossary and file naming convention

## Steps

1. Confirm the pair: the source file and its locale-suffixed counterpart sit in the same directory with the same base name, using the suffix the project already uses; create a missing side first.
2. Add the mutual cross-reference: each side links to the other by relative path in its first paragraph, with matching wording and order.
3. Align structure: H1, section order, table column and row counts, and code fence language tags correspond item by item; never add or remove a section on one side only.
4. Unify terminology: consult [i18n/reference.md](../../references/docs/i18n/reference.md) and use one rendering per concept throughout; keep proper nouns, commands, and paths in their original form.
5. Re-check links: relative links on both sides point at files that exist, and anchors also exist in the target-language version.

## References

- Rule: [i18n/rule.md](../../rules/docs/i18n/rule.md)
- Reference: [i18n/reference.md](../../references/docs/i18n/reference.md)
- Template: [template.md](../../templates/docs/template.md)
- Skill: [docs-review](../docs-review/SKILL.md)

## Done criteria

- Both files exist as a pair and their cross-references point at each other correctly
- Structure aligns item by item with no section added on one side only
- Terminology is consistent and code and commands are untranslated

## Failure handling

- The target language lacks the concept: keep the original term and add a parenthetical gloss instead of coining a word
- The two sides have already diverged: reorder the target side to match the source language, then translate
- A link breaks on the target side: repoint it at the target-language file, or create that file
