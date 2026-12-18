# reference

Rule: [rule.md](../../../rules/code/vue/rule.md)

## Authoritative sources

- Official Vue documentation (vuejs.org): guide, API, and style guide (vuejs.org/style-guide)
- Vue Router (router.vuejs.org), Pinia (pinia.vuejs.org)
- Vue Test Utils (test-utils.vuejs.org), Vite (vite.dev), VueUse (vueuse.org)

## Key concepts

| Concept | Key points |
| ---- | ---- |
| SFC compilation | `<script setup>` expands into `setup()` at compile time and exposes top-level bindings to the template |
| `ref` and `reactive` | `ref` needs `.value` and holds any type; `reactive` only wraps objects and loses reactivity when destructured |
| One-way data flow | Props flow down, emits flow up, and the parent performs the mutation |
| computed caching | Recomputes only when dependencies change, so it suits derivation rather than side effects |
| Lifecycle | Pair `onMounted` with `onUnmounted` / `onWatcherCleanup` |
| Template diffing | The key decides node reuse; only a stable id enables correct DOM reuse |

## Common pitfalls

- Losing reactivity after destructuring a `reactive` object or props (use `toRefs` or read `props` directly)
- Writing derived values back through `watch`, creating two sources of truth
- Using `v-if` and `v-for` on the same element: in Vue 3, `v-if` evaluates first and cannot see the loop variable
- Using an index as the key, so component state misaligns after a list reorder
- Deep-watching large objects, which degrades performance
- Forgetting to clean up listeners in `onUnmounted`, so handlers still fire after the component is destroyed

## Ecosystem

- State and routing: Pinia, Vue Router
- Utilities: VueUse, vue-i18n
- Build and test: Vite, Vitest, Vue Test Utils, Playwright
- Quality: vue-tsc, eslint-plugin-vue, prettier
