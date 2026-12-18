# reference

Rule: [rule.md](../../../rules/project/unit/rule.md)

Knowledge base for build units; rules live in `rules\project\unit`.

## Why the unit, not the directory or the file

- Blast radius: a change confined to one unit rebuilds, retests, and redeploys only that unit, so the cost of a change is bounded by its unit instead of by the repository.
- Parallel work: two units with disjoint paths and no shared build command can be worked at the same time; splitting by directory alone does not give that when both halves share one lock file.
- Independent acceptance: a unit with its own test entry point can be proven before its consumers change, and a failure names one unit.
- Replacement: a boundary that matches a contract lets a host be swapped without touching consumers, which is how a reserved directory grows into an implementation.
- A file boundary is too fine: files share the invariants and the build of their unit and cannot be built, tested, or released alone.

## The four criteria

- Build command and artifact: proves the unit can be reproduced from a checkout without its neighbours.
- Dependency graph with its own lock file or workspace membership: proves that installing or updating one unit's dependencies cannot silently change another's.
- Test entry point: proves acceptance is decided without starting the whole system.
- Release or deploy cadence: proves versioning and deployment stop at the boundary; a unit that ships only when another ships is a module of that other unit.

## Recording the units

A repository records its units in one table: the unit, its artifact, and the evidence for each criterion. A row whose evidence cell is empty is not a unit yet.

| Unit | Evidence |
| ---- | ---- |
| `service` | Its own package, build command, and test entry point; its contract is the API it serves |
| `web-client` | Its own build emitting static assets; consumes the service API only |
| `engine` | One workspace with one lock file and one build command; its members share it |
| `engine-plugins` | A detached workspace and lock file; heavier optional dependencies stay out of the main build |

## Common misjudgements

- Counting a reserved directory as a unit because a structure document lists it: a directory that holds only a README and an agent note is a placeholder, not a unit.
- Counting a directory as a unit because it has its own README; a README is documentation, not a build boundary.
- Counting each member of a workspace as a unit: members that share one lock file and one build command are one unit, while a detached workspace with its own lock file and dependency set is separate.
- Counting a planned component that is not yet buildable; a unit exists when its build command exists.
- Splitting by technology instead of by product; the server and the client are separate units because each produces its own artifact.

## Relationship to task division

- The order is unit, then module, then task; a task inside one unit is validated by that unit alone.
- A batch runs in parallel when its tasks stay in disjoint units.
- A task that must touch two units to pass acceptance is evidence of a wrong boundary, not of a large task.

## Sources

- Parnas, "On the Criteria To Be Used in Decomposing Systems into Modules" (1972): information hiding as the criterion that makes a boundary replaceable.
- Reproducible Builds project: pinned inputs and identical outputs as the test of an isolated build.
- Cargo workspaces documentation: workspace membership, the shared lock file, and per-member artifacts.
- Hermetic build systems (Bazel, Nix): dependency closure and action graph as the unit of rebuild.
- Monorepo package-boundary practice: a package as the smallest thing that is versioned and consumed on its own.
