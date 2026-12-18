# rule

Knowledge base: [reference.md](../../../references/workflow/release/reference.md)

## Scope

What stands between a green check run and a released version: pre-release checks, staged exposure and its observation window, rollback judgment, the two rollback paths, and where the release record goes. Version numbers and changelog wording belong to [opensource/release](../../opensource/release/rule.md); the document set belongs to [docs/lifecycle](../../docs/lifecycle/rule.md).

## Pre-release checks

- Every check script in `scripts\` passes on the commit that is tagged.
- The project's own test suite passes when the project ships executable code; a repository without runtime code records that instead.
- The version is written in the manifests before the tag is cut.
- The changes the version carries sit under `[Unreleased]` in `CHANGELOG.md` before the tag is cut.
- A test report for the version exists and names the commands it ran.
- A rollback drill runs on the same artifacts before the first deployment of the version.
- The database is backed up before a data migration runs.
- The release owner notifies the owners of the queue rows that ship and the person operating the service.

## Staging

- Expose the version to the internal instance or one client first.
- Expose the remaining clients only after that first stage passes its check cycle.
- Keep the previous version deployable until the observation window closes.

## Observation window

- Observe the version through at least one day of normal use before calling it stable.
- Cover the API routes and pages the release touches during the window.
- Record the window's start and end in the release record.

## Rollback judgment

- Roll back when a check script fails twice on the released version, when the smoke API fails, or when a client reports a blocked documented route.
- Any person who observes one of those signals may stop the release; the release owner decides whether to roll back.
- A version that fails its observation window is rolled back, not patched in place.

## Code rollback

- Revert the release commits and cut a release containing only the revert; never move or delete a published tag.
- Redeploy the previous version, then run the smoke API against it.

## Data rollback

- Restore the backup taken before the migration, then verify row counts and the golden values the migration touched.
- Record a data rollback as its own step, separate from the code rollback.

## Release record

- Turn the `[Unreleased]` heading in `CHANGELOG.md` into the released version's heading.
- Publish a release note from [templates/docs/release-notes/template.md](../../../templates/docs/release-notes/template.md) with the tag.
- State the version, the date, the checks observed, the observation window, and whether a rollback happened.

Skill entry point: [skills/workflow/SKILL.md](../../../skills/workflow/SKILL.md). Category index: [rule.md](../rule.md).
