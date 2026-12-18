# rule

Knowledge base: [reference.md](../../../references/code/typescript/reference.md); template: [template.md](../../../templates/code/typescript/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

`.ts` / `.tsx` source files, `tsconfig.json`, `.d.ts` declarations, and Node services, browser applications, and libraries published with TypeScript.

## Naming and layout

- Use kebab-case file names (`user-repository.ts`); type names are PascalCase without an `I` prefix; constants are UPPER_SNAKE_CASE.
- One cohesive module per directory; `index.ts` only re-exports; shared cross-module types live in `src/types/`.

## Toolchain

| Stage | Command / configuration |
| ---- | ---- |
| typecheck | `tsc --noEmit`, mandatory in CI; validate output with a separate `tsconfig.build.json` |
| lint / format | ESLint with type-aware `typescript-eslint` rules plus Prettier, `eslint --max-warnings 0` |

Required options: `strict`, `noUncheckedIndexedAccess`, `exactOptionalPropertyTypes`, `moduleResolution: node16|bundler`. ESM consistency is guaranteed jointly by `type` in `package.json`, `module` in `tsconfig`, and the build output.

## Testing

- Prefer vitest (jest only for legacy projects); keep tests next to the code with a `*.test.ts` name; for a defect write the failing case first, and pin type contracts at compile time with `expectTypeOf`.

## Must

- Enable `strict` fully; suppress a type error only with `// @ts-expect-error` and a stated reason.
- Land external input (`JSON.parse`, `fetch`, `process.env`, event arguments) as `unknown`, validate it, then narrow; declare explicit return types on public exports.

## Should

- Use discriminated unions with exhaustive `switch` (a `never` fallback); validate literal shapes with `satisfies` while keeping the narrow inferred type; prefer `in` / `instanceof` / type guards over `as`; use `import type` for type-only dependencies.

## Prohibited

- `any`, the non-null assertion `!`, and `as unknown as T`; `enum`; mixing `require` with `import`; committing unused exports.
