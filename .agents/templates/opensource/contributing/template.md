# template

Rule: [repo/rule.md](../../../rules/opensource/repo/rule.md)

## Purpose

Generate `CONTRIBUTING.md`. One read should carry an outside contributor through "ask a question -> change code -> open a PR".

## Skeleton

````markdown
# Contributing

Thanks for taking part. This document explains how to ask questions, set up the environment, and submit changes.

## How to contribute
- Bugs: search Issues first, then use the `bug_report` template if nothing matches; describe the scenario and expectation for requests with the `feature_request` template.
- Documentation and tests can go straight to a PR; do **not** open a public issue for a security vulnerability, follow [SECURITY.md](SECURITY.md) instead.

## Development environment
Prerequisites: <runtime and version>, <package manager and version>.

```bash
<install dependencies command>
<run tests command>
```

## Commit conventions
- Format `<type>(<scope>): <subject>`; types limited to `feat`, `fix`, `docs`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`.
- Breaking changes use `type!:` or `BREAKING CHANGE: <description>` in the body; run `<static check command>` before committing.

## Pull request flow
1. Branch from `<main>` as `<type>/<description>`, keep a single intent, fill in the PR template, and link the issue.
2. After one CODEOWNERS approval and a fully green CI run, merge with `<squash|merge|rebase>` and delete the branch.

## Code of conduct
Participation implies agreement with [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md); report violations to <contact>.
````

## Placeholders

`<runtime and version>`, `<package manager and version>`, `<install dependencies command>`, `<run tests command>`, `<static check command>`, `<main>`, `<type>`, `<description>`, `<squash|merge|rebase>`, `<contact>`, plus `<type>` / `<scope>` / `<subject>` / `<description>` inside the commit format.

## Filling guide

- Replace every `<...>` with a real value, and make sure each command runs as written in a clean checkout.
- The commit type set matches `../../../rules/opensource/repo/rule.md`; do not start a second list here.
- Link the code of conduct instead of inlining it, and put the DCO or CLA choice under "Commit conventions".
- Write the file in English only: no language switcher and no parallel translation.
