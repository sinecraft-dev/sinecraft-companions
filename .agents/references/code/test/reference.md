# reference

Corresponding rule: [test](../../../rules/code/test/rule.md).

## Authoritative sources

- Martin Fowler: the Test Pyramid and the taxonomy of test doubles
- xUnit Test Patterns (Gerard Meszaros): test smells and refactorings
- Growing Object-Oriented Software, Guided by Tests: letting tests drive design
- Framework documentation: Jest / Vitest, pytest, Go `testing`, Rust `#[test]`, JUnit 5, xUnit.net, XCTest
- Tooling: Testcontainers, Playwright, Cypress

## Layers and ratios

| Layer | Volume | Runtime | Failure localization |
| ---- | ---- | ---- | ---- |
| Unit | Majority | Milliseconds | Down to the function |
| Integration | Secondary | Seconds | Down to the module boundary |
| End-to-end | Few | Minutes | Down to the flow, not the code |

An inverted pyramid (many end-to-end tests, few unit tests) makes feedback slow and failures hard to localize.

## Causes of flaky tests

| Cause | Symptom | Fix |
| ---- | ---- | ---- |
| Time | Depends on the current instant, crosses time zones or days | Inject a clock, pin the time zone |
| Network | Hits a real service, DNS jitter | Contract double or local container |
| Shared state | Depends on execution order, shares a database | Per-test data, transaction rollback |
| Concurrency | Races, port conflicts, parallel writes to one file | Random ports, temporary directories, explicit synchronization |
| Randomness | Unseeded generator, assertions on UUIDs | Fixed seed, match by pattern |
| Resources | Files or connections left open | `defer` / `with` / `using` to guarantee release |

## Naming and structure

- Name tests `should_<behavior>_when_<condition>` and describe observable behavior.
- Separate the Given-When-Then sections with blank lines so a failure stage is obvious; assert one theme per case and use parameterized (table-driven) tests for multiple inputs of the same behavior.
- Keep the test file next to the file under test with the same name, or distinguish it with a `_test` / `.test` / `.spec` suffix.

## Common pitfalls

- Asserting implementation details (private method call counts) or over-mocking, so tests break on every refactor and fail on integration
- Covering only the happy path while error branches stay untested; treating coverage as a target and writing assertion-free tests
- Ignoring skip markers (`skip`, `xit`) and warnings until they pile up
