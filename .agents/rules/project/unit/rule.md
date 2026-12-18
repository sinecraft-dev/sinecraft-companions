# rule

Knowledge base: [reference.md](../../../references/project/unit/reference.md)

## Scope

The boundary, registry, and review of build units: what counts as one, where the list lives, and when a boundary is redrawn. Module layering inside a unit belongs to [code/module](../../code/module/rule.md).

## Definition

- A build unit must own all four: a build command that produces an artifact, a dependency graph with its own lock file or workspace membership, a test entry point that runs without another unit, and a release or deploy cadence of its own.
- A directory that fails any one of the four criteria is a module, not a build unit.
- Two directories that share one lock file and one build command are one build unit.

## Order

- Build units are divided first, modules second, tasks third.
- A task must stay inside one build unit; work that must move two units is two tasks.
- A boundary change must land before the tasks that depend on it.

## Contract

- Every unit must state its owning path, external contract, acceptance command, and the boundary inside which it is replaceable.
- A unit's external contract must be HTTP routes, a CLI, serialized files, or an exported package.
- A unit's acceptance command must pass against that unit alone.

## Registry

- The unit list is the Build units table in `docs\architecture.md`.
- Adding a unit or changing its boundary must update that table in the same commit.
- A directory absent from that table must not be treated as a build unit.

## Communication

- Units must communicate only through their external contracts.
- A unit must not import another unit's source, read another unit's database or data files, or share undeclared global state.
- Data crossing a unit boundary must travel through the owning unit's API or a serialized file.

## Review

- Redraw the boundary and update the table when one change must touch two units to pass acceptance, when two units depend on each other, or when a unit cannot build alone.
- Merge or split a unit in the same change when one of the four criteria stops holding.

Skill entry point: [skills\project\SKILL.md](../../../skills/project/SKILL.md). Category index: [rule.md](../rule.md).
