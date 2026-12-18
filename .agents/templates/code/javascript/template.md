# template

Rule: [rule.md](../../../rules/code/javascript/rule.md)

## Purpose

Add an ESM module: named export, input validation, uniform error return, with vitest cases. After copying, replace `<module-name>` and `<functionName>`.

## Skeleton

```js
// <module-name>.js
/**
 * @param {unknown} input
 * @returns {{ ok: true, value: string } | { ok: false, error: string }}
 */
export function <functionName>(input) {
  if (typeof input !== 'string' || input.trim() === '') return { ok: false, error: 'input must be a non-empty string' };
  return { ok: true, value: input.trim() };
}
```
```js
// <module-name>.test.js
import { expect, it } from 'vitest';
import { <functionName> } from './<module-name>.js';
it('should_return_error_when_input_blank', () => {
  expect(<functionName>('  ')).toEqual({ ok: false, error: 'input must be a non-empty string' });
});
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<module-name>` | File base name, kebab-case |
| `<functionName>` | Named export, camelCase starting with a verb |

## Filling guide

- Export named APIs only and avoid `export default`; importers must append the `.js` extension; an async version returns `Promise<...>` and still returns the error object after an internal `try/catch`.
