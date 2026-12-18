# template

Rule: [rule.md](../../../rules/code/react/rule.md)

## Purpose

Add a presentational component plus RTL cases: props driven, stable keys, assertions by accessible name. Replace `<ComponentName>`, `<Entity>`, and `<field>`.

## Skeleton

```tsx
export interface <Entity> { id: string; <field>: string }
export function <ComponentName>({ items, onSelect }: { items: <Entity>[]; onSelect: (id: string) => void }) {
  if (items.length === 0) return <p>No data yet</p>
  return (
    <ul>
      {items.map((i) => (<li key={i.id}><button type="button" onClick={() => onSelect(i.id)}>{i.<field>}</button></li>))}
    </ul>
  )
}
```
```tsx
import { render, screen } from '@testing-library/react'
import { expect, it } from 'vitest'
import { <ComponentName> } from './<ComponentName>'
it('should_render_empty_state_when_items_absent', () => {
  render(<<ComponentName> items={[]} onSelect={() => {}} />)
  expect(screen.getByText('No data yet')).toBeTruthy()
})
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<ComponentName>` | PascalCase component name, identical to the file name |
| `<Entity>` / `<field>` | List item type and the field it displays |

## Filling guide

- Presentational components never fetch or send requests; the container fetches and passes `items` and `onSelect`; keep the test file next to the component with the same base name plus `.test.tsx`.
