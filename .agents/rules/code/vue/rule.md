# rule

Knowledge base: [reference.md](../../../references/code/vue/reference.md); template: [template.md](../../../templates/code/vue/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

`.vue` single-file components, `composables/`, `stores/`, `router/`, and the configuration of a Vue 3 application.

## Naming and layout

- Component files are multi-word PascalCase (`UserCard.vue`); single-word names are prohibited. Separate directories into `components/base`, `components/features`, `composables`, and `stores`.
- Name composables `use<Noun>` in files such as `use-user.ts`; declare props in camelCase and use kebab-case in templates.

## Toolchain

| Stage | Command / configuration |
| ---- | ---- |
| typecheck | `vue-tsc --noEmit`, mandatory in CI |
| lint | ESLint (`eslint --max-warnings 0`) with `eslint-plugin-vue` and `@vue/eslint-config-typescript` |
| format | Prettier with one shared configuration for templates and scripts |

Build with Vite; keep exactly four script categories in `scripts`: `dev` / `build` / `test` / `typecheck`.

## Testing

- Test components with vitest and `@vue/test-utils` (jsdom); query by accessible role and never assert internal data; cover key flows with Playwright end-to-end tests.

## Must

- Use the Composition API only, with SFC blocks ordered `<script setup lang="ts">`, then `<template>`, then `<style scoped>`.
- Declare props and emits with explicit types: `defineProps<{...}>()` and `defineEmits<{...}>()`; props are read-only, so changes go through emits.
- Every `v-for` carries a `:key` using a stable business id, never an array index.

## Should

- Lift state to the nearest common parent or to Pinia, and derive values with `computed` instead of writing back through `watch`; extract components longer than 300 lines into composables; clean up listeners and timers in `onUnmounted`.

## Prohibited

- Mixing the Options API with `<script setup>`, mutating props directly, using `v-if` and `v-for` on the same element, implicit global event buses, and rendering untrusted content with `v-html`.
