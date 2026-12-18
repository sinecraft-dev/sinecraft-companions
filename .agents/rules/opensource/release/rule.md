# rule

## Scope

Any externally delivered artifact that carries a version number: libraries, CLIs, service images, configuration packages. Covers both the first release and hotfixes.

## Must

### Version number (SemVer 2.0.0)

Format `MAJOR.MINOR.PATCH`, optionally with a pre-release `-rc.1` and build metadata `+build.1` (the latter does not participate in comparison).

| Digit | When it increments | Criterion |
| ---- | ---- | ---- |
| MAJOR | Public interface is incompatible | A published exported symbol is deleted, renamed, has its signature changed, or changes meaning |
| MINOR | Capability is added in a backward-compatible way | New export, new optional parameter, extended behavior with old usage unchanged |
| PATCH | Defect is fixed in a backward-compatible way | Output correctness fix, documentation and internal implementation adjustment |

- `0.y.z` marks development; any increment of `y` counts as potentially incompatible and still requires a CHANGELOG note.
- One release increments exactly one digit; with multiple changes take the highest level (a MAJOR change means no MINOR entry).

### Change log (Keep a Changelog 1.1.0)

- The file is fixed at the root as `CHANGELOG.md`, written for users, and does not record internal commit churn.
- Unreleased content sits at the top as `## [Unreleased]`; every published version is `## [<version>] - <YYYY-MM-DD>`.
- Entries use only the six sections, in fixed order: `Added`, `Changed`, `Deprecated`, `Removed`, `Fixed`, `Security`. Delete empty sections; one line per entry, starting with a verb, with an issue or PR number.

### Commit message (Conventional Commits 1.0.0)

- Format `<type>(<scope>): <subject>`; the subject uses the imperative mood, starts lowercase, and takes no trailing period.
- Allowed types: `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`.
- Breaking changes use `type!:` or `type(scope)!:` and add `BREAKING CHANGE: <description>` to the body.
- One commit does one thing; `feat` and `fix` directly decide MINOR / PATCH, `BREAKING CHANGE` decides MAJOR.

### Release consistency

- The top published version in `CHANGELOG.md`, the Git tag (`v<version>`), and the package metadata version must be identical.
- Breaking changes need upgrade notes: impact surface, migration steps, and old-versus-new usage side by side, written in both the CHANGELOG and the release notes.
- Tag a commit that passed the full CI run; do not rewrite history after tagging.

## Should

- Generate the CHANGELOG section from the commit range since the previous tag so the entries stay auditable.
- Keep pre-release identifiers increasing (`-rc.1`, `-rc.2`) and never promote a pre-release build to `latest` silently.

## Prohibited

- Reusing or rolling back a published version number; deleting a published tag or entry.
- Changing the version number by hand without updating the CHANGELOG, or the reverse.
- Meaningless types such as `misc`, `update`, `changes`, or a vague subject.
