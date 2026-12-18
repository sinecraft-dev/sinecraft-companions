# reference

## Purpose

Explain why the repository-file rules exist and where each mechanism is documented, so a reviewer can judge whether a root directory is actually discoverable by GitHub and by newcomers.

## Authoritative sources

- GitHub Docs "About community profiles for public repositories": how health files are discovered and surfaced.
- GitHub Docs "About issue and pull request templates": the `ISSUE_TEMPLATE` directory, `config.yml`, multiple templates, and form-style templates.
- GitHub Docs "About CODEOWNERS file": file location precedence, path pattern syntax, automatic review requests.
- GitHub Docs "About security policies": where `SECURITY.md` is displayed and organization-level default files.

## Why the required files matter

| File | Problem it solves | Symptom when missing |
| ---- | ---- | ---- |
| `README.md` | A stranger decides in 30 seconds whether this is relevant | First screen shows only badges, no positioning |
| `LICENSE` | License boundary and legal certainty | No license means all rights reserved by default; companies cannot adopt it |
| `CONTRIBUTING.md` | Lowers the cost of outside contributions | Contributors repeatedly ask about the same flow |
| `CODE_OF_CONDUCT.md` | Basis for handling conflict | No arbitration standard; maintainers improvise |
| `SECURITY.md` | Routes vulnerabilities to a private channel | Vulnerabilities get disclosed in a public issue |
| `CHANGELOG.md` | Basis for upgrade decisions | Users can only read commits and guess the impact |
| `CODEOWNERS` | Automatic review routing | Changes sit unreviewed for a long time |

## Template mechanics

- Two forms exist: the single file `pull_request_template.md` and the directory `.github/PULL_REQUEST_TEMPLATE/`; multiple templates distinguish the default branch from release branches.
- Issue forms (`*.yml` with `body[].type`) yield more structured information than Markdown templates, at the cost of free-form layout.
- `config.yml` controls the "blank issue" switch and external links, which can point at a discussion forum or a private security report.
- `labels` in a template are applied automatically; the value must match an existing repository label, otherwise it is silently ignored.

## Common pitfalls

- `CODEOWNERS` placed in both `.github/` and the repository root: only one is read, the other is silently ignored.
- A wildcard `*` placed at the top of the file, which disables every specific rule after it.
- Issue template `labels` that do not match repository labels: the label is not applied and no error is raised.
- Every health file present but still unrecognized because the files sit in `docs/` rather than the root or `.github/`.
- Duplicate documents for the same artifact drifting apart, so readers cannot tell which copy is authoritative.

## Ecosystem

- Dependabot: dependency upgrade PRs and security advisories, with per-ecosystem frequency and grouping configuration.
- labeler (actions/labeler): applies labels by path and complements `CODEOWNERS`.
- issue-label-manager and stale: label bootstrapping and stale issue cleanup.
- The Contributor Covenant supplies ready-made code of conduct text; GitHub's template repository is a reference for security policies.
