# reference

Knowledge base for the open-source area: it answers "why is the rule written this way" and "where to verify", and carries no binding constraints.

## Index

| Name | Link | Content |
| ---- | ---- | ---- |
| Repository files | [link](repo/reference.md) | Community health file list, template mechanics, CODEOWNERS syntax, automation ecosystem |
| Release | [link](release/reference.md) | SemVer decision logic, Keep a Changelog structure, Conventional Commits parsing, release automation |
| License | [link](license/reference.md) | Common license comparison, SPDX, REUSE, third-party notices, DCO versus CLA |

## Purpose

- Read the topic rule first (`rules\opensource\<topic>\rule.md`) to settle "what to do".
- This directory adds background, sources, and pitfalls, used to judge rule boundaries, write review comments, and answer "why".
- When a copy-ready skeleton is needed, go to `templates\opensource\` and never quote one from this directory.

## Inclusion criteria

- Every conclusion traces back to a public authoritative source (specification text, platform documentation, license list).
- Write only facts relevant to a decision; do not restate rule clauses, and do not record internal project history.
- Examples are minimal verifiable snippets with a source link attached.

## Content boundaries

| Belongs here | Does not belong here |
| ---- | ---- |
| Specification highlights, decision logic, common misuse | Constraints such as "must" and "prohibited" (those live in rules) |
| Tool capability and trade-offs | Concrete configuration values of this project |
| Clause differences and applicable scenarios | Legal advice |
