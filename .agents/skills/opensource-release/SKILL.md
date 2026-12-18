---
name: opensource-release
description: Cut a release - changelog, semantic version, upgrade notes, and tag. Use when cutting a release or shipping a breaking change.
---

# skill

## When to use

Releasing, tagging, or merging a change that contains breaking changes.

## Inputs

- Commits and pull requests since the previous release
- Current version and target version

## Steps

1. Converge the CHANGELOG: merge entries into the Added / Changed / Deprecated / Removed / Fixed / Security categories of [changelog/template.md](../../templates/opensource/changelog/template.md) and keep only user-visible changes.
2. Choose the version: judge major / minor / patch by SemVer; a breaking change requires a major bump, and prereleases use the `-alpha.N` / `-beta.N` suffix.
3. Write upgrade notes: for each item give the old form, the new form, the migration script, and the rollback path; put breaking changes in their own section.
4. Tag and cross-check: the tag name matches the version and the release notes match that version's section.
5. Check [release/rule.md](../../rules/opensource/release/rule.md) to confirm branches, signing, artifacts, and announcements are all in place.

## References

- Rules: [release/rule.md](../../rules/opensource/release/rule.md), [repo/rule.md](../../rules/opensource/repo/rule.md)
- Template: [changelog/template.md](../../templates/opensource/changelog/template.md)
- Reference: [reference.md](../../references/docs/reference.md)
- Skills: [opensource-pr](../opensource-pr/SKILL.md), [code-pre-push](../code-pre-push/SKILL.md)

## Done criteria

- CHANGELOG sections and tags map one-to-one
- The version number matches the nature of the change
- Upgrade notes contain the old form, the new form, and the rollback path

## Failure handling

- Unsure whether a change is breaking: treat it as breaking and provide a compatible path in the notes
- A missing entry: add it from the commit list, without rewriting already published sections
- A released version must be rolled back: publish a new patch version and never rewrite an existing tag
