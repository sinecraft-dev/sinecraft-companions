# reference

## Purpose

Explain how the three release conventions fit together and how a version decision is actually derived, so reviewers can justify a MAJOR / MINOR / PATCH call and spot a mislabeled commit.

## Authoritative sources

- semver.org "Semantic Versioning 2.0.0": version format, precedence comparison rules, `0.y.z` and pre-release semantics.
- keepachangelog.com "Keep a Changelog 1.1.0": definitions of the six entry categories and the "for humans, not machines" stance.
- conventionalcommits.org "Conventional Commits 1.0.0": type set, and the rules for `!` and `BREAKING CHANGE:`.
- Ecosystem release documentation: npm `npm version`, Python PEP 440, Cargo semver compatibility conventions.

## How the three conventions relate

| Convention | Governs | Input | Output |
| ---- | ---- | ---- | ---- |
| Conventional Commits | Meaning of a single commit | Commit message | Parsable type / scope / breaking flag |
| SemVer | How the version number changes | Change set | `MAJOR.MINOR.PATCH` |
| Keep a Changelog | How changes are told to users | Release scope | `CHANGELOG.md` grouped into six categories |

The chain: commits from the previous tag to HEAD -> aggregate by type -> a breaking flag means MAJOR (bump `y` while in `0.y`) -> `feat` only means MINOR, everything else PATCH -> generate the CHANGELOG section and tag.

## SemVer details

- The pre-release `1.2.0-rc.1` has lower precedence than `1.2.0` but still higher than `1.1.x`.
- Build metadata `+build.5` does not participate in precedence comparison; it only identifies a build.
- The baseline for "backward compatible" is the published public interface, not internal implementation or documentation wording.
- A withdrawn release does not roll back the version number; ship a new PATCH and explain the withdrawal.

## Common pitfalls

- A fix written as `feat`, inflating MINOR; or a performance optimization written as `fix`, hiding a behavior change.
- `BREAKING CHANGE:` placed on the subject line, where parsers cannot read it (it must be in the body or footer).
- A CHANGELOG assembled verbatim from commit messages, so users read a string of `chore` entries.
- Mixing tag names with and without a `v` prefix, which breaks comparison link generation.
- A pre-release build tagged as `latest`, forcing users into an unintended upgrade.

## Ecosystem

- release-please: generates a PR from Conventional Commits, maintains version and CHANGELOG, and tags the release.
- semantic-release: a fully automated release pipeline whose plugins decide the version and the distribution channels.
- changesets: accumulates per change file, suited to independent multi-package releases in a monorepo.
- git-cliff and conventional-changelog: generate a CHANGELOG from history and serve as a migration starting point.
