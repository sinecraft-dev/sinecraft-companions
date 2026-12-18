# rule

Knowledge base: [reference.md](../../../references/docs/maintenance/reference.md)

## Scope

Ownership, review, staleness, and withdrawal for documents under `docs\`. The document set and its timing come from [lifecycle](../lifecycle/rule.md); pairing and structure come from [i18n](../i18n/rule.md) and [writing](../writing/rule.md).

## Single ownership table

- `docs\owners.md` holds the only ownership table; do not repeat an owner list in a rule or another document.
- Put every engineering document under `docs\` in exactly one area row of that table.
- Name one owner per row. With no assigned people, the owner is the role `maintainers`.
- Update the area row in the same change that adds, moves, or removes a document.

## Review cadence

- Review architecture and decisions every six months.
- Review usage and guides every quarter.
- Review design and page specifications whenever the page changes.
- Review setting whenever its data source changes.
- Review verification before every release.
- Review project structure, agent layer, and scripts whenever the structure changes.
- Set the `Last reviewed` cell to the review date when the review completes.

## Staleness

Treat a document as stale when any holds:

- its content contradicts the code, data, or contract it describes;
- a path or link it cites no longer resolves;
- its `Last reviewed` date is older than the cadence for its area.

Correct or withdraw a stale document before the batch that found it closes.

## Withdrawal

- Move reasoning worth keeping into `.agents\notes\archived\`.
- Mark a superseded ADR `superseded by NNNN` in its status line.
- Link the replacement from the text that remains.
- Delete the file once no inbound link points to it.

## Archive gate

Before deleting a document:

1. Confirm no document links to it.
2. Update its area row in `docs\owners.md`.
3. Run `pwsh scripts/check-docs.ps1`; it must pass.

Skill entry point: [skills/docs/SKILL.md](../../../skills/docs/SKILL.md). Category index: [rule.md](../rule.md).
