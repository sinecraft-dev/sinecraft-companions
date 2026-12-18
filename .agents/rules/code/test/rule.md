# rule

Companion knowledge base: [test](../../../references/code/test/reference.md); skill: [skill](../../../skills/code/SKILL.md); templates: [templates](../../../templates/code/template.md).

## Scope

Tests accompanying all production code, including unit, integration, and end-to-end tests; one-off scripts and purely declarative files are excluded.

## Layers

| Layer | Scope | Dependencies | Goal |
| ---- | ---- | ---- | ---- |
| Unit | A single function or class | All doubles | Fast, deterministic, branch coverage |
| Integration | Modules against real boundaries | Real database or file system | Verify contracts and configuration |
| End-to-end | User journeys | Full runtime environment | Verify key flows work |

Follow the test pyramid for proportions: unit tests dominate, integration tests cover key boundaries, and end-to-end tests keep only primary flows.

## Must

- New features and defect fixes ship with tests; changes without tests do not enter review.
- For a defect, first write a failing reproduction case, confirm the failure matches the report, then change the implementation.
- Name tests `should_<behavior>_when_<condition>`, describing observable behavior rather than internals.
- Assert one behavior per test; one test file per unit under test.
- Assert concrete values, not merely "not null" or "does not throw".

## Isolation

- Tests share no mutable state, do not depend on execution order, and run alone or in parallel.
- Control time through an injected clock instead of `sleep`; seed randomness.
- Never touch the real network; use contract doubles or local containers for external services.
- Each test creates and cleans up its own data using temporary directories and transaction rollback.

## Test double scope

- Double only boundaries (network, clock, file system, randomness), not the internal collaborators of the unit under test.
- Excessive mocking couples tests to the implementation; assert interaction counts only for protocol constraints that truly matter.
- Prefer real objects and in-memory implementations (in-memory repositories, temporary databases) before mocks.
