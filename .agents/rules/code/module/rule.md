# rule

Knowledge base: [reference.md](../../../references/code/module/reference.md)

## Scope

Module boundaries and dependency direction. Directory layout, entry points and size limits live in [style/rule.md](../style/rule.md); build units and their registry live in [unit/rule.md](../../project/unit/rule.md).

## Boundaries

- A module owns one responsibility and one data shape; a change to that responsibility stays inside the module.
- Expose modules only through the entry point named in [style/rule.md](../style/rule.md); importing an internal file is a boundary violation, not a shortcut.
- A caller depends on the published export only, never on a module's internal state, file layout or storage tables.
- Do not export a symbol for a consumer that does not exist; add the export when the second consumer lands.

## Dependency direction

- Dependencies point one way: clients -> API -> domain modules -> data access -> storage and data files. A reverse import is forbidden.
- A module must not import from a layer above it, and a module must not be imported by its own dependencies.
- Cross-unit calls go through the published contract (HTTP route, CLI, serialized file, package export); never import another unit's source or read its data files.
- Shared code lives below both consumers. A helper two modules need belongs in a shared module both may import; a helper only one module needs stays private to it.

## Cycles and splits

- Break a cycle by moving the shared part down or inverting one side behind an interface; a cycle hidden behind a deferred import is still a cycle.
- Split a module when it owns two responsibilities that change for different reasons, or when one half is reused without the other; do not split by file count alone.
- A split lands with the dependency table in `docs\architecture.md` updated in the same commit.

## Registry

- A new module or a changed boundary updates the dependency table and the build unit table in `docs/architecture.md` in the same commit.
- A dependency that crosses a build unit is a contract change: state it in `docs/architecture.md` before the code lands.

Skill entry point: [skills/code/SKILL.md](../../../skills/code/SKILL.md). Category index: [rule.md](../rule.md).
