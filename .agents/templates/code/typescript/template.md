# template

Rule: [rule.md](../../../rules/code/typescript/rule.md)

## Purpose

Add a TypeScript module with runtime validation: entity type, parse function, and vitest cases. After copying, replace `<module-name>`, `<Entity>`, `<field>`, and `<type>`.

## Skeleton

```ts
// <module-name>.ts
export interface <Entity> { readonly id: string; <field>: <type>; }
export type <Entity>Result = { ok: true; value: <Entity> } | { ok: false; error: string };
export function parse<Entity>(input: unknown): <Entity>Result {
  if (typeof input !== 'object' || input === null) return { ok: false, error: 'input is not an object' };
  const record = input as Record<string, unknown>;
  if (typeof record.id !== 'string') return { ok: false, error: 'missing id' };
  return { ok: true, value: { id: record.id, <field>: record.<field> as <type> } };
}
```
```ts
// <module-name>.test.ts
import { expect, it } from 'vitest';
import { parse<Entity> } from './<module-name>';
it('should_return_error_when_input_invalid', () => {
  expect(parse<Entity>(null)).toEqual({ ok: false, error: 'input is not an object' });
});
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<Entity>` | Domain model name, PascalCase, for example `User` |
| `<field>` / `<type>` / `<module-name>` | Business field, its type, and the file base name (kebab-case) |

## Filling guide

- Validate one field per line and state exactly what is missing in the error message; return a Result value instead of throwing so callers must handle `ok === false`.
