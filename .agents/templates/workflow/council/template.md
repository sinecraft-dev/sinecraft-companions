# template

Governing rule: [council](../../../rules/workflow/council/rule.md)

## Purpose

A persistent JSON record for one consequential proposal and voting round. The same record owns membership, evidence, and outcome; notes link it.

## Skeleton

```json
{
  "id": "D-001",
  "status": "proposed",
  "subject": "<decision>",
  "task": "T-000",
  "mandate": "<authorized objective and limits>",
  "supersedes": null,
  "revision": 1,
  "chair": "<actual coordinator handle>",
  "electorate": [],
  "excludedSeats": [],
  "constraints": [],
  "options": [],
  "suggestions": [],
  "ballots": [],
  "selected": null,
  "alternatives": [],
  "execution": {
    "authorized": false,
    "evidence": "",
    "pending": []
  },
  "reviewTrigger": "<new evidence or measurable condition>"
}
```

## Placeholders and row shapes

| Field | Content |
| ---- | ---- |
| `id`, `task` | Unique decision ID and existing implementation or analysis task |
| `status` | `proposed`, `voting`, `decided`, `blocked`, or `superseded` |
| `mandate`, `subject`, `reviewTrigger` | Concrete scope, one decision, and reopening condition |
| `chair` | Actual coordinator handle; not an invented voter |
| `electorate` row | `{"participant":"handle","kind":"human or agent","seats":["seat"],"evidence":"evaluation source"}` |
| `excludedSeats` row | `{"seat":"interest","reason":"why unaffected or unavailable"}` |
| `constraints` row | `{"id":"K1","requirement":"mandatory boundary","evidence":"source"}` |
| `options` row | `{"id":"A","route":"one implementation route","benefits":"value","costs":"effort, fees, delay","risks":"uncertainty","eligible":true,"constraintEvidence":"why all constraints pass","validation":"check"}` |
| `suggestions` row | `{"author":"contributor handle","text":"suggested change","evidence":"source reference","response":"adopted, deferred, declined, or pending, with reason"}`; omit from earlier records if absent |
| `ballots` row | `{"participant":"handle","revision":1,"choice":"A or abstain","evidence":"returned evaluation source","confidence":"high, medium, or low","risks":"remaining risks","objections":"response to material objections"}` |
| `selected` | One option ID only after a valid majority, otherwise `null` |
| `alternatives` row | `{"option":"B","disposition":"deferred or rejected","reason":"why","revisit":"trigger or not planned"}` |
| `execution` | Permission evidence and remaining actions requiring explicit consent; a vote is not this evidence |
| `supersedes` | Earlier decision ID for a new round, otherwise `null` |

## Filling instructions

- Start with an empty ballot list; fill only from actual returned evaluations.
- Record suggestions separately, whether or not the contributor is in the electorate. A suggestion never adds a vote or grants execution consent.
- Freeze electorate and options before collecting ballots; incrementing a revision does not carry old votes forward.
- List concrete evidence locations without credentials or sensitive payloads.
- Record minority objections in ballots and reasons for every non-selected option.
- Validate the record with `node scripts/check-council.mjs`; passing structural validation does not verify the truth of evidence or grant execution permission.
