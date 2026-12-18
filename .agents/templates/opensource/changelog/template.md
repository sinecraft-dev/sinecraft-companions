# template

Rule: [release/rule.md](../../../rules/opensource/release/rule.md)

## Purpose

Generate `CHANGELOG.md`. Record the user-visible impact of each version; do not record internal commit churn.

## Skeleton

```markdown
# Changelog

All notable changes to this project are documented in this file. The format follows Keep a Changelog 1.1.0 and the version numbers follow SemVer 2.0.0.

## [Unreleased]

### Added
- <New capability, starting with a verb, with #issue>
### Changed
- <Adjustment to existing behavior>
### Deprecated
- <Capability to be removed, naming the removal version>
### Removed
- <Capability removed in this version>
### Fixed
- <User-visible defect fix>
### Security
- <Vulnerability fix; when needed, describe it confidentially and point at SECURITY.md>

[Unreleased]: https://<host>/<owner>/<repo>/compare/v<version>...HEAD
[<version>]: https://<host>/<owner>/<repo>/compare/v<prev>...v<version>
```

## Placeholders

`<version>` version number without the `v` prefix, `<YYYY-MM-DD>` release date in ISO format, `<prev>` previous published version, `<owner>` / `<repo>` repository owner and name, `<host>` hosting domain, `<issue>` related issue number.

## Filling guide

- Keep only sections that have content; when `Unreleased` is empty keep the heading but leave no empty sections.
- On release, add `## [<version>] - <YYYY-MM-DD>`, move the whole `Unreleased` section down, and add the comparison link.
- Each entry states the impact on users; a breaking change appends "**BREAKING**: <how to migrate>".
- Keep code identifiers and issue numbers verbatim.
