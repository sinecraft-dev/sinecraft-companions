# AGENTS

Council records preserve route selection, not implementation state or execution permission.

- Entry: [council.md](council.md); seats: [members.md](members.md).
- [Participation](participation.md) is the user-facing entry. Keep required consent separate from suggestions and ballots; record consent in the outcome evidence, not as a vote.
- Rule: [council](../rules/workflow/council/rule.md); skill: [workflow-council](../skills/workflow-council/SKILL.md); skeleton: [template](../templates/workflow/council/template.md).
- Keep one JSON file per round under `records/`, with its index in [records.md](records/records.md).
- Never fabricate participants, evidence, or ballots. A draft has an empty ballot list.
- Preserve closed records; a revised proposal gets a new ID and links the old record.
- No credentials, personal data, or raw confidential payloads belong here.
