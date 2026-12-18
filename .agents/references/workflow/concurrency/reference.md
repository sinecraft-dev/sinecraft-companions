# reference

Rule: [rule.md](../../../rules/workflow/concurrency/rule.md)

## Authoritative sources

- Gene Amdahl, "Validity of the single processor approach": the serial fraction bounds the speedup
- Fred Brooks, "The Mythical Man-Month": communication cost grows with the number of workers
- Git worktrees and agent isolation: disjoint checkouts as the mechanical guarantee of non-interference
- Continuous integration practice: one validation pass per integration point, not per commit

## Core concepts

| Concept | Meaning |
| ---- | ---- |
| Concurrency group | The set of units allowed to run at the same time |
| Disjoint paths | No two units in a group edit the same file |
| Shared contract | An interface, schema, or export that all units depend on; it forces serial work |
| Batch validation | One build and test pass after the last unit of a group lands |
| Isolated worktree | A separate checkout, used when paths cannot be kept disjoint |
| Partial merge | Landing the units that passed and requeueing the rest |

## Why disjoint paths and not "careful editing"

- Two edits to one file produce a merge conflict that costs more than serial work would have
- A conflict discovered at validation time invalidates the validation that already ran
- A path check is mechanical and cheap; an intention to be careful is neither

## Common pitfalls

- Splitting by topic rather than by path, so two units touch the same file
- Validating per unit, which multiplies the cost and still misses integration failures
- Keeping an independent unit in the main session while sub-agents idle
- Relaunching a sub-agent that returned nothing, which repeats the same failure
- Blocking the whole batch on one failed unit instead of merging the rest
- Claiming parallelism in the reply without a path check behind it

## Recommended ecosystem

- Isolation: `git worktree`, containerised runners, per-agent checkouts
- Orchestration: one bounded prompt per sub-agent, with owned paths stated
- Validation: the same gate script for a batch as for a single change
