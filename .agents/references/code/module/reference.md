# reference

Knowledge base for module boundaries; rules live in `rules\code\module`, skills in `skills\code`. The requirement side of a boundary lives in `rules\project\unit`; the layout and entry-point part lives in `rules\code\style`.

## Why boundaries are declared, not discovered

A module boundary is a promise about what may change without breaking a caller. When the promise is unwritten, a caller reaches for whatever is convenient, and the next change to the module's internals breaks callers that were never supposed to know about them. The cost shows up much later, as a change that "should be local" touching four call sites.

Parnas's criterion still applies: decompose by what is likely to change together and hide that behind an interface, not by the order in which code is written. A boundary that follows the code's current shape rather than its reasons to change will have to be redrawn at the first feature.

## Direction of dependency

Depend in the direction of stability. Storage and data files are the least stable part of a system (schema, format, migrations), so nothing above them should be imported by them; domain code depends on data access, and the API layer depends on domain code.

The dependency rule is asymmetric on purpose: a lower layer may not know its callers. The common violation is a domain module that imports an HTTP response helper because it wanted to return a status string; the fix is to return a result the API layer maps, not to move the helper down.

A typical layering:

- The transport layer (an HTTP handler or CLI entry) owns request parsing, status mapping, and error envelopes; domain modules own rules and calculation; the data layer owns schema and transactions. A domain module importing the transport layer is a cycle by construction.
- The client reaches the server only over its API; no client imports server code or opens the database.
- A shared contract module holds the types, coordinates, and formats both sides exchange; consumers import them and never redefine them, and it depends on nothing but itself.
- A detached workspace may take third-party dependencies and may depend on the contract, yet never joins the main workspace. The boundary is the reason the main build stays possible offline.

## Shared code

Sharing is a decision about ownership, not about reuse. A helper moves to a shared module when the second consumer appears, because at that point someone must own its contract and its tests. A helper exported "in case" has no owner and no consumer to define its behavior.

When two modules need similar but not identical behavior, prefer duplication with a clear owner over a shared abstraction that has to guess. The second real divergence is the signal that the abstraction is wrong.

## Cycles

A cycle means the two modules are one module that was written in two files. Two legitimate fixes:

1. Move the part both sides need down into a module below both.
2. Invert one edge behind an interface, so the lower module depends on an abstraction declared where it lives.

Deferring an import to hide the cycle leaves the dependency in place and makes it load-order sensitive; it fails under a different entry point or a test runner that imports files in another order.

## Sources

- Parnas, "On the Criteria To Be Used in Decomposing Systems into Modules" (1972): information hiding as the decomposition criterion.
- Martin, "The Dependency Rule" in Clean Architecture (2017): source dependencies point inward, toward stable policy.
- Acyclic Dependencies Principle (Martin): the dependency graph of modules must be acyclic.
- Stable Dependencies Principle (Martin): depend on components less likely to change than yourself.
