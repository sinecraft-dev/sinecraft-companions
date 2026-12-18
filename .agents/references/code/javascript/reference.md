# reference

Rule: [rule.md](../../../rules/code/javascript/rule.md)

## Authoritative sources

- MDN Web Docs (developer.mozilla.org): language and Web API reference
- The ECMA-262 specification (tc39.es/ecma262): the final authority on language semantics
- Node.js documentation (nodejs.org): ESM / CJS and `package.json` fields
- ESLint (eslint.org), Prettier (prettier.io), Vitest (vitest.dev), Can I Use (caniuse.com)

## Key concepts

| Concept | Key points |
| ---- | ---- |
| ESM and CJS | ESM supports static analysis and top-level `await`; CJS uses runtime `require`, and each produces a different interop shape |
| Event loop | Synchronous code, then microtasks (promises), then macrotasks; ordering after `await` is easy to misjudge |
| Promise semantics | A rejection must be handled, otherwise it raises unhandledRejection |
| Optional chaining and nullish coalescing | `?.` short-circuits; `??` applies only to `null` / `undefined` |
| Module resolution | `exports` / `imports` determine visible subpaths and conditional exports |
| Strict mode | ESM is strict by default; scripts need `'use strict'` |

## Common pitfalls

- `==` coercion: `null == undefined` is true, and so is `0 == ''`
- Supplying defaults with `||`, so `0`, `''`, and `false` are replaced
- Writing an `async` callback inside `forEach`, which the outer scope never awaits
- Losing `this` after a method is destructured
- Wrapping `default` one layer too deep during CJS interop
- Listeners and timers never removed, so memory grows in long-lived pages

## Ecosystem

- Testing: vitest, jsdom, happy-dom
- Build: vite, esbuild, rollup
- Quality: eslint, prettier, knip
- Runtime validation: zod, valibot
