# rule

## Scope

The repository's public license statement, third-party dependency license compliance, and contributor rights agreements (DCO / CLA).

## LICENSE

- The file name at the repository root is fixed as `LICENSE` (no extension, no `.md`), and it contains the full text of the chosen license.
- The license name must match the package metadata: `license` in `package.json`, `license` in `pyproject.toml`, `license` in `Cargo.toml`, `PackageLicenseExpression` in `.csproj`.
- Use SPDX identifiers (`MIT`, `Apache-2.0`, `GPL-3.0-only`); ambiguous names such as `GPL` or `BSD` are not allowed.
- When the text needs editing (for example filling a copyright line), change only the bracketed placeholder and never the clauses; if upstream provides an Apache-2.0 `NOTICE` file, keep it alongside.
- Dual or multiple licensing must state the selection mechanism outside `LICENSE`, and the README license section must agree with it.
- The README "License" section links to `LICENSE` and does not restate the clauses.

## Dependency license audit

- Audit the license of every dependency before adding or upgrading it, and record the result in `THIRD_PARTY_NOTICES.md`.
- Each entry contains at least: package name, version, license SPDX identifier, purpose, and source link.
- A dependency incompatible with this repository's license must not be introduced (for example, an MIT project statically linking a strong copyleft library).
- Transitive dependencies are audited too; re-check the list when the lock file changes and drop entries for removed dependencies.
- Treat license check results from supply-chain tooling as audit evidence; an unknown license counts as a blocker.

## DCO and CLA

- Choose one, never both; write the choice into `CONTRIBUTING.md`.
- DCO: the commit message carries `Signed-off-by: Name <email>` matching the commit author; CI fails when it is missing.
- CLA: `CONTRIBUTING.md` gives the signing entry point and trigger conditions, and states which contributions need a signature.
- Record the effective version and date of any switch in `CONTRIBUTING.md`; past commits are not migrated retroactively.

## Must

- Provide `LICENSE` with full text at the repository root and keep every package metadata license field identical to it.
- Provide `THIRD_PARTY_NOTICES.md` covering each direct dependency.
- State DCO or CLA in `CONTRIBUTING.md` and enforce it in CI.

## Prohibited

- A missing `LICENSE`, a summarized license, or an external link in its place.
- A dependency list out of sync with the lock file, or an unresolved "unknown license" entry.
- A contribution guide that mentions neither DCO nor CLA.
- Claiming a license in the README or documentation that differs from the actual `LICENSE`.
