# rule

## Scope

The root directory of a repository published as open source, and the root directory of any sub-package released independently.

## Required files

| File | Location | Language | Purpose |
| ---- | ---- | ---- | ---- |
| `README.md` | root | English | Project positioning and entry point |
| `LICENSE` | root | English | Full license text, kept verbatim |
| `CONTRIBUTING.md` | root | English | Contribution flow and commit conventions |
| `CODE_OF_CONDUCT.md` | root | English | Code of conduct |
| `SECURITY.md` | root | English | Vulnerability reporting channel and supported versions |
| `CHANGELOG.md` | root | English | Change log written for users |
| `THIRD_PARTY_NOTICES.md` | root | English | Third-party dependency license notices |
| `CODEOWNERS` | root, `.github\`, or `docs\` | English | Review ownership, machine-parsed |
| Issue templates | `.github\ISSUE_TEMPLATE\` | English | Structured bug reports and requests |
| PR template | `.github\pull_request_template.md` | English | Change description skeleton |
| workflows | `.github\workflows\` | English | CI, release, static checks |

One canonical file per artifact: `README.md`, `CONTRIBUTING.md`, `CHANGELOG.md`, and `SECURITY.md` are written in English with no parallel language variant and no language switcher.
`LICENSE`, `CODEOWNERS`, and workflows are not localized; `THIRD_PARTY_NOTICES.md` keeps the upstream English text and full license text.

## Issue and PR templates

- Issue templates are split by type and cover at least `bug_report` and `feature_request`, each with `name`, `description`, and `labels`.
- The body requires either "steps to reproduce / expected behavior / actual behavior" or "use case / expected outcome".
- The PR template includes: summary, change type, related issue, how it was tested, breaking changes, and a checklist.
- Checklist items are checkable and verifiable; expressions such as "well tested" that cannot be audited are prohibited.

## CODEOWNERS

- Each line is `path-pattern  @user-or-@team`, with paths relative to the repository root.
- Cover at least build scripts, release configuration, and license and security related files.
- Do not list users or teams that do not exist; write organization teams as `@org/team`; put wildcard rules last.

## Must

- Provide `README.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, `SECURITY.md`, `CHANGELOG.md`, `LICENSE`, and `THIRD_PARTY_NOTICES.md` at the repository root.
- Provide at least one issue template set and one PR template under `.github\`.
- Keep `CODEOWNERS` entries resolvable to real users or teams.

## Should

- Keep the README first screen to project positioning, audience, and the shortest path to a working install.
- State the review turnaround expectation in `CONTRIBUTING.md` rather than in a separate document.

## Prohibited

- A README or CONTRIBUTING written in a language other than English, or shipped as parallel language variants.
- Replacing the `LICENSE` full text with a summary or an external link.
- Templates left with `todo` markers, uncleared placeholders, or references to nonexistent issue numbers; using Release notes in place of `CHANGELOG.md`.
