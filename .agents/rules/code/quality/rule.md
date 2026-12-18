# rule

Companion knowledge base: [quality](../../../references/code/quality/reference.md); skill: [skill](../../../skills/code/SKILL.md); templates: [templates](../../../templates/code/template.md).

## Scope

All code that performs external interaction or has a failure branch: IO, network, database, files, subprocesses, third-party SDKs.

## Reuse before writing

- Read the project's reuse document before adding a helper, a request, or a projection; a concern with a listed single source is imported, never re-implemented.
- Views call the project's single HTTP client; importing the transport directly or building a URL in a view is a defect.
- Cross-cutting concerns — current project, error text, number display, storage — each have one module; a second read or a second formatter is a defect.
- A helper earns a shared module at its second consumer; the duplicate is deleted in the same commit that introduces the shared one.
- A new shared unit is registered in the project's reuse document in the same commit.

## Function design

- One function performs one job; a description that needs "and" means two functions.
- Data enters as parameters and leaves as a return; no hidden global state, and every dependency is explicit.
- At most four positional parameters; beyond that pass one options object. Validate type and range at entry.
- Return one primary result. Failure is explicit; never return `null` or a sentinel to mean failure.
- Name functions verb plus noun using domain terms; booleans use the `is`/`has`/`can` prefix.
- Keep a function near one screen (roughly 80 lines) and one nesting level per branch; extract named steps when the body reads as a list.
- Prefer pure functions: time, randomness, network, and storage stay at the edges.
- A helper earns a shared module at its second consumer; the duplicate is deleted in the same commit.

## API design

- Paths are plural resource nouns under a stable base; a verb path exists only for an action that is not CRUD.
- GET is safe and idempotent, PUT replaces and is idempotent, PATCH is partial, POST creates or acts, DELETE is idempotent.
- Status codes carry the outcome: 200, 201, 204, 400, 401, 403, 404, 409, 422, 429, 500. An error never returns 200.
- Every error body has one shape (`{ error, code?, details? }`) and names the offending field and the fix.
- Validate at the boundary before business logic; allowlist formats; encode path parameters.
- Paging, filtering, and sorting are explicit query parameters with documented defaults.
- Within a version, change additively; a breaking change gets a new path or version and a deprecation window.
- One client wrapper per endpoint: it encodes path parameters, returns the payload, carries no UI concern, and shares one error normaliser.

## Error handling

- Every call that can fail must be handled explicitly; never swallow failures with an empty `catch {}` or `_ = err`.
- Add context when an error crosses an abstraction boundary (`%w`, `from e`, inner exception) without rewriting the original cause.
- Low-level code returns error codes; the boundary layer translates them into domain errors mapped to responses, so codes never leak into business logic.
- Do not use exceptions for control flow; express expected branches with return values or enums.

## Input boundaries

- Values entering system boundaries (HTTP, CLI, messages, files, environment variables) are validated before reaching internal code.
- Validate type, range, length, format, and enum membership, and name the offending field in the error message.
- Use parameterized queries and context-aware escaping; never concatenate SQL, shell, or HTML.
- Parse external data with an explicit schema (Zod, pydantic, serde) and reject unknown fields.

## Timeouts and concurrency

- Set timeouts on every network and blocking call; clients without a default must receive one explicitly.
- Retry only idempotent operations, with a bounded count, exponential backoff, and jitter.
- Protect shared concurrent state with immutable data or explicit synchronization; coroutines and tasks must have a cancellation path (`context`, `CancellationToken`, `AbortSignal`).

## Logging

- Emit structured output (JSON or key-value pairs), never string concatenation; level meanings are fixed: `error` needs a human, `warn` self-heals, `info` marks a state change, `debug` supports investigation.
- Record timestamp, level, event, correlation id, and key parameters; never log passwords, tokens, or full identity numbers. Log an error once and only propagate it in other layers.

## Side effects and dependencies

- Concentrate side effects (IO, clock, randomness, network) in boundary layers and keep core logic pure.
- A new third-party dependency requires a review note on purpose, size, maintenance status, license, and alternatives; prefer the standard library, and pulling in a whole framework for one small feature is prohibited.

## Prohibited

- Catching an exception and silently continuing
- Replacing proper synchronization with `sleep`, or issuing unbounded concurrent requests inside a loop
- Writing configuration and secrets into code
