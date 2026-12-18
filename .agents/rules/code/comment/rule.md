# rule

Companion knowledge base: [comment](../../../references/code/comment/reference.md); skill: [skill](../../../skills/code/SKILL.md); templates: [templates](../../../templates/code/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md).

## Scope

Comments and documentation comments in all source code and configuration; user-facing documentation is covered by `..\..\docs\rule.md` and `..\..\docs\writing\rule.md`.

## What to write

- Comments explain why; the code itself expresses what.
- Worth commenting: non-obvious trade-offs, workarounds for upstream defects, performance constraints, the origin of a business rule, concurrency assumptions.
- Do not restate the code; delete comments such as `// increment i`.
- Extract complex expressions into named variables before considering a comment.

## Public API documentation comments

- Exported functions, types, constants, and modules require documentation comments in the official language format: JSDoc / TSDoc, docstrings, Go doc, rustdoc, Javadoc, XML doc.
- Cover at least: a one-sentence purpose, parameter meaning and constraints, return value, thrown errors, side effects, and a minimal example.
- The first sentence stands alone and becomes the summary that tools index.
- Update comments together with behavior changes; a stale comment is a defect.

## TODO and FIXME

- Format: `TODO(owner or issue link): concrete action`. A TODO without an owner may not be merged.
- `FIXME` marks a known defect and must link an issue; `HACK` marks a temporary workaround and must state the removal condition.
- Delete markers once the corresponding work is done; clear long-standing markers during review.

## Automated check

- Comments are validated by `scripts/check-comments.ps1`; CI runs it on every push and pull request.
- The check enforces marker format, rejects `XXX` and `HACK`, and limits comment lines to 120 characters.
- A failing check blocks merge. Fix the comment; never relax the check to pass.
## Prohibited

- Commented-out dead code; version control owns history
- Change-log style comments (`// 2024-05-01 changed xxx`)
- Attribution and date comments (`// author: xxx`)
- Disabling type checking or lint through comments without stating why
- Comments that contradict the code
