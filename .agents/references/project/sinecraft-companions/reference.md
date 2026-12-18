# reference

Rule: [rule.md](../../../rules/project/sinecraft-companions/rule.md)

## Core concepts

| Layer | Audience | Holds |
| ---- | ---- | ---- |
| `.agents/rules` | Agents | What must be true, including project-owned domain requirements |
| `.agents/references` | Agents | Why a requirement exists, with sources and comparisons |
| `.agents/templates` | Agents | Skeletons for artifacts a task produces |
| `docs/` | People | Narrative, guides, adoption paths, and decision reports |
| `docs/design` | People and agents | Design specification that a rule or task cites |

## Why the split

An agent reads `.agents` first, so a requirement that only exists in `docs/` competes with prose it may summarise away. Putting domain requirements in `.agents/rules/project/<slug>` keeps them short, testable, and adjacent to the workflow rules, while `docs/` stays the readable, linked narrative for a person.

The two layers are not duplicates: the rule states the constraint, the document explains the context and may link the rule.

## Loader boundary

The loader boundary rule comes from the owner: the deobfuscated Minecraft bodies of Fabric, Forge, and NeoForge are not one shared body. Each loader toolchain prepares its own Minecraft input and its own artifact, so a source set is shared across loaders only when it names no Minecraft class. Code that touches Minecraft is written once per loader, in the loader project, and is checked against the Minecraft input of that loader.

## Common pitfalls

- Reading a Minecraft signature in the deobfuscated sources of one loader and reusing it in the adapter of another loader.
- Placing a class with a Minecraft import in the shared source set, which then compiles on one loader and fails or behaves differently on another.
- Copying a whole design document into a rule, so the rule becomes prose nobody reads.
- Writing the same requirement in both `docs/` and `.agents`, so the two drift.
- Keeping the placeholder name `this` after the project is named, so the path no longer says whose rules they are.
- Recording a domain decision only in a note or a chat reply, where no rule or task cites it.

## Recommended ecosystem

- The workflow rules that route this content: [authorization](../../../rules/workflow/authorization/rule.md), [intake](../../../rules/workflow/intake/rule.md).
- The note lifecycle that records why a domain decision changed: [note.md](../../../notes/note.md).
