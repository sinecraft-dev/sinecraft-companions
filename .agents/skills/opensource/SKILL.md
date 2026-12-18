---
name: opensource
description: Prepare and release an open-source repository - required files, versioning, changelog, licensing. Use when initializing a repo or cutting a release.
---

# skill

## When to use

Run the open-source rules end to end: bootstrap repository files, decide a version, update the CHANGELOG, audit licenses, and ship a release with consistent identifiers.

- A new repository is going public and its community health files must be completed.
- A release is being prepared: the version number must be decided, `CHANGELOG.md` updated, and the tag created.
- A new dependency or license change is introduced, or a PR is reviewed for compliance with the open-source rules.

## Inputs

| Input | Required | Description |
| ---- | ---- | ---- |
| Repository state | Yes | Existing file list, current version, lock file |
| Release scope | On release | Commits or change set from the previous tag to HEAD |
| License choice | First open-sourcing | Project intent and dependency ecosystem |
| Contributor mechanism | First open-sourcing | DCO or CLA |

## Steps

1. **Bootstrap repository files**: walk the required-file table in `rules\opensource\repo\rule.md` item by item; copy the skeleton from `templates\opensource\` for anything missing, then fill it in. Every artifact has exactly one file and no language variant.
2. **Decide the version and CHANGELOG**: apply `rules\opensource\release\rule.md` to classify MAJOR / MINOR / PATCH; group changes into the six sections and add upgrade notes for breaking changes.
3. **Audit licenses and third-party notices**: confirm `LICENSE` matches the package metadata; record new dependencies in `THIRD_PARTY_NOTICES.md`; confirm DCO or CLA is stated in `CONTRIBUTING.md`.
4. **Execute the release**: align the package metadata version, the top version in `CHANGELOG.md`, and the tag name; tag a commit with a fully green CI run; reuse the same text for the GitHub Release notes.

Before leaving a step, self-check against the requirements in that topic's rule; do not continue while a requirement fails.

## References

- Rules: [rule.md](../../rules/opensource/rule.md)
- Knowledge base: [reference.md](../../references/opensource/reference.md)
- Templates: [template.md](../../templates/opensource/template.md)

## Done criteria

- Every required file exists, once each, and no artifact ships a parallel language variant.
- The package metadata version, the tag, and the top CHANGELOG version are the same string.
- `LICENSE` matches the package metadata, third-party notices cover the lock file's direct dependencies, and breaking changes appear in both the CHANGELOG and the release notes with migration steps.

## Failure handling

- Missing file and no source content: create the skeleton, mark the open items, list them as blockers in the PR description, and do not commit empty files.
- Version conflict or tag already exists: stop the release, check whether a version with that name already shipped, and move to a new PATCH version.
- Unknown dependency license counts as a blocker: contact upstream or swap the library; a missing DCO / CLA pauses merging until it is added and dated in `CONTRIBUTING`.
