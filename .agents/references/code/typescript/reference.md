# reference

Rule: [rule.md](../../../rules/code/typescript/rule.md)

## Authoritative sources

- Official TypeScript documentation (typescriptlang.org): the Handbook, the `tsconfig` reference, release notes
- typescript-eslint (typescript-eslint.io): type-aware rules and configuration guidance
- DefinitelyTyped (github.com/DefinitelyTyped/DefinitelyTyped): community declaration files
- Prettier (prettier.io), Vitest (vitest.dev), MDN Web Docs (developer.mozilla.org)

## Key concepts

| Concept | Key points |
| ---- | ---- |
| Structural typing | Compatibility depends on shape, not name; excess property checks only happen on direct literal assignment |
| Type narrowing | `typeof` / `in` / `instanceof` / discriminant fields / type guard functions |
| `unknown` and `never` | `unknown` is the safe top type; `never` backs exhaustiveness checks |
| `satisfies` | Validates that an expression matches a target type while keeping the narrow inferred type |
| Type erasure | No type information exists at runtime, so validation needs a separate runtime plan |
| ESM resolution | `module`, `moduleResolution`, `type`, and the bundler target must agree |

## Common pitfalls

- `any` spreading along the call chain while `strict` is disabled piece by piece, removing all protection
- Using `as` assertions instead of validation, deferring errors to runtime
- `enum` emitting runtime code whose behavior differs from an `as const` union
- `tsc` and the bundler resolving differently, producing "compiles fine, module not found at runtime"
- Circular dependencies combined with type re-exports, yielding `undefined` at runtime

## Ecosystem

- Runtime validation: zod, valibot
- Build: vite, tsup, esbuild
- Testing: vitest, jest with ts-jest
- Quality: typescript-eslint, prettier, knip
