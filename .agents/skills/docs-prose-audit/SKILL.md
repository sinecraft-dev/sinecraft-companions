---
name: docs-prose-audit
description: Audit prose and comments for leaked reasoning and change narration. Use when documents or comments are about to be committed.
---

# skill

## When to use

Auditing prose, comments, and documentation for reasoning leakage: change narration, reviewer perspective, audit identifiers, control-flow restatement, and vague wording.

## Inputs

- Files or diffs to audit
- Target audience (external users / maintainers)

## Steps

1. Scan for change narration: find relative-to-history phrasing such as "previously", "no longer", "this change", and "changed to", and rewrite it as a statement about the current state.
2. Scan for reviewer perspective: delete wording that refers to the review process, such as "in this pull request" or "this commit"; the body describes the artifact itself.
3. Scan for audit identifiers and ticket references: comments carry no issue numbers or review items; provenance worth keeping moves to the pull request description or a note.
4. Scan for control-flow narration: comments do not restate how the code walks, only why it walks that way and which constraints apply.
5. Scan for vague wording: replace "may", "probably", "temporarily", "several" with definite conditions and values, or delete the sentence.
6. Produce an itemized list: file, line number, original sentence, and a rewrite suggestion, ordered by severity.

## References

- Rules: [writing/rule.md](../../rules/docs/writing/rule.md), [wording/rule.md](../../rules/docs/wording/rule.md), [comment/rule.md](../../rules/code/comment/rule.md)
- Reference: [writing/reference.md](../../references/docs/writing/reference.md), [wording/reference.md](../../references/docs/wording/reference.md)
- Skills: [docs-review](../docs-review/SKILL.md), [code-review](../code-review/SKILL.md)

## Done criteria

- All five leakage classes are checked and report "none found" when clean
- Every suggestion is a sentence that can be substituted directly
- The rewrite does not drop a necessary constraint

## Failure handling

- History narration is hard to separate from a necessary compatibility note: put the compatibility note into the upgrade documentation and keep only the current state in the body
- Deleting a comment would lose meaning: add the "why", not the "what"
- A term already has an established use in the project: keep it rather than normalizing it
