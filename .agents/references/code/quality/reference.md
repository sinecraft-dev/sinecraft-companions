# reference

Corresponding rule: [quality](../../../rules/code/quality/rule.md).

## Authoritative sources

- Google SRE Book and Workbook: error budgets, timeout design, retries and cascading failure, actionable alerting
- OWASP ASVS and the Cheat Sheet Series: input validation and injection defense
- The Twelve-Factor App: logs as event streams, configuration separated from code
- RFC 9110: idempotency and retryable semantics; per-language error handling documentation (Go `errors`, Rust `Result`, Python exception chaining)
- API design guidance on resource naming, method semantics, status codes, and error contracts

## Error classification

The dividing line is whether a retry can change the outcome. Retrying what cannot change only amplifies the incident.

| Category | Examples | Handling |
| ---- | ---- | ---- |
| Recoverable | Timeouts, rate limits, temporary unavailability | Retry (idempotent with backoff), degrade, return a readable error |
| Non-recoverable | Authentication failure, missing resource, invalid argument | Fail fast with a precise reason, no retry |
| Programming error | Null dereference, out-of-range, unreachable branch | Assertion failure, crash fast, fix the code |

## Log levels

Logs are an event stream: every entry carries timestamp, level, event name, correlation id, and key fields, avoiding multi-line stack traces mixed with free text.

| Level | When to use | Needs a human |
| ---- | ---- | ---- |
| error | Failed request, data inconsistency, unavailable dependency | Yes |
| warn | Anomaly already recovered, approaching a threshold | No, but watch the trend |
| info | Startup, configuration load, state transition | No |
| debug | Branch details, external responses | No, disabled by default |

## Timeouts, retries, and validation

- Timeouts decrease along the call chain: the upstream timeout exceeds the sum of downstream timeouts, so an abandoned upstream call does not leave downstream work running.
- Only idempotent operations may be retried; use exponential backoff with jitter, cap at 3 attempts, and pair it with a circuit breaker and a retry budget.
- Cancellation propagates through the whole chain: `context.Context`, `CancellationToken`, `AbortSignal`.
- Prefer allowlists over denylists: permitted characters, formats, and enum values. Validate once at the trust boundary and encode output by context (HTML escaping, SQL parameterization, shell argument arrays).
- For file uploads, validate type, size, and content sniffing, then rename before storing.

## Function design

| Principle | Requirement | Failure it prevents |
| ---- | ---- | ---- |
| Single responsibility | One function performs one job, describable without "and" | A change in one behaviour breaks another |
| High cohesion | Steps belong to the same job: validate, compute, return | A function that is a bag of unrelated branches |
| Low coupling | Data enters as parameters and leaves as a return; dependencies are explicit | Hidden globals that make tests and reuse impossible |
| Parameter rules | At most four positional parameters; beyond that one options object; validate types and ranges at entry | Silent misuse and boolean explosions |
| Return rules | One primary result; failure is explicit (throw or Result), never `null` as an error | Callers cannot tell empty from broken |
| Naming | Verb plus noun (`formatNumber`, `loadMap`), domain terms, no vague abbreviations | A name that hides the side effect |
| Size | About one screen, roughly 80 lines; one level of nesting per branch | Review fatigue and untested paths |
| Purity | Same input, same output; time, randomness, network, storage live at the edges | Flaky tests and order-dependent bugs |
| Errors | Validate at entry, add context when crossing a boundary, never swallow | Double failure and lost causes |
| Duplication | A block repeated with the same meaning becomes a named function; the old copies are deleted | Drift between copies |

Function workflow: split the requirement into function-sized steps, fix inputs and outputs before the body, write the body around one job, then test the normal path, each boundary, and each failure. A shared helper is justified at its second consumer, and its duplicate is deleted in the same commit.

## API design

| Decision | Rule | Reason |
| ---- | ---- | ---- |
| Resource naming | Plural nouns under a stable base (`/terms`, `/maps/:id`); a verb path only for an action that is not CRUD (`/formulas/evaluate`) | Predictable discovery |
| Methods | GET safe and idempotent, PUT full replace and idempotent, PATCH partial, POST create or action, DELETE idempotent | Clients and proxies may retry safely |
| Status codes | 200 read, 201 create, 204 no content, 400 malformed, 401 unauthenticated, 403 forbidden, 404 missing, 409 conflict, 422 invalid semantics, 429 throttled, 500 server | Monitoring and clients branch on the code |
| Error body | One shape everywhere: `{ error, code?, details? }`; the message names the field and the fix | One client-side parser |
| Validation | At the boundary, before business logic; name the offending field; allowlist formats | Injection and partial writes |
| Idempotency | PUT and DELETE repeatable; a retried POST carries a client key when duplication matters | Retry storms and duplicate records |
| Paging and filtering | Explicit page and page size or a cursor, with a total when cheap; filters and sort as query parameters with documented defaults | A stable list contract |
| Payloads | One shape per resource, no envelope that changes per endpoint; binary and large text have their own route | Predictable clients |
| Compatibility | Additive changes only within a version; a breaking change gets a new path or version with a deprecation window | No silent client breakage |
| Client wrapper | One function per endpoint, encodes path parameters, returns the payload, carries no UI concerns, and shares one error normaliser | One place to change transport |

An endpoint is documented in the project inventory with its resource, method, handler, and client wrapper in the same commit that adds it.

## Common pitfalls

- Catching an exception and returning `null`, disguising failure as an empty value
- Wrapping error bodies in HTTP 200, so monitoring never sees the failure
- Unbounded retries that turn an outage into a retry storm; logging tokens or identity numbers
