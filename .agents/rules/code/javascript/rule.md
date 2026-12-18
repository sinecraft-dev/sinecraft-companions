# rule

Knowledge base: [reference.md](../../../references/code/javascript/reference.md); template: [template.md](../../../templates/code/javascript/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

`.js` / `.mjs` / `.cjs` source files, the `type` and `exports` fields of `package.json`, and scripts running in the browser or Node.

## Naming and layout

- File names are kebab-case; variables are camelCase, classes PascalCase, constants UPPER_SNAKE_CASE; mark behavior hooks with `data-*` instead of encoding logic in classes.
- The entry point is `src/main.js`, pure functions live in `src/lib/`, and cross-package imports use the `#` subpaths declared in the `imports` field.

## Toolchain

| Stage | Command / configuration |
| ---- | ---- |
| lint | ESLint flat config, `eslint --max-warnings 0` |
| format | Prettier plus `eslint-config-prettier`, so the two never fight over rules |
| typecheck | JSDoc based: `tsc --noEmit --allowJs --checkJs` |

Record browser compatibility targets in `browserslist` (or the bundler `target`) and confirm them with `npx browserslist`; set `"type": "module"` in `package.json` for ESM packages.

## Testing

- Prefer vitest (use jsdom or happy-dom for browser-related logic); for an async defect, write the failing `await expect(...).rejects` case first.

## Must

- One module format per package, with CommonJS files named explicitly `.cjs`; perform interop only at the boundary layer and never mix `require` with `import`.
- Always compare with `===` / `!==`; access nullable values with `?.` and supply defaults with `??` (not `||`, which swallows `0` and `''`).

## Should

- Every `await` and promise chain has a `try/catch` or `.catch()`; use `Promise.all` for independent tasks and `Promise.allSettled` when all results are needed.

## Prohibited

- `var`, implicit globals, `eval` / `new Function`, serial `await` inside a loop, mutating built-in prototypes.
