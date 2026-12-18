# template

Rule: [rule.md](../../../rules/code/vue/rule.md)

## Purpose

Add a controlled presentational component: typed props, emits, and a named slot, with `@vue/test-utils` cases. Replace `<ComponentName>`, `<entity>`, and `<field>`.

## Skeleton

```vue
<script setup lang="ts">
const props = defineProps<{ <entity>: { id: string; <field>: string }; selected?: boolean }>()
const emit = defineEmits<{ select: [id: string] }>()
</script>
<template>
  <article :aria-pressed="selected"><h2>{{ <entity>.<field> }}</h2>
    <button type="button" @click="emit('select', <entity>.id)">Select</button><slot name="footer" />
  </article>
</template>
```
```ts
import { mount } from '@vue/test-utils'
import { expect, it } from 'vitest'
import <ComponentName> from './<ComponentName>.vue'
it('should_emit_id_when_clicked', async () => {
  const w = mount(<ComponentName>, { props: { <entity>: { id: '1', <field>: 'x' } } })
  await w.get('button').trigger('click'); expect(w.emitted('select')?.[0]).toEqual(['1'])
})
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<ComponentName>` | Multi-word PascalCase component name, identical to the file name |
| `<entity>` / `<field>` | Domain object in props and the field it displays |

## Filling guide

- The component only reads props and emits every change to the parent; add `scoped` to styles; keep the test file next to the component with the same name plus `.test.ts`.
