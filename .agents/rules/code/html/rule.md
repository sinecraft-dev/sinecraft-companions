# rule

Knowledge base: [reference.md](../../../references/code/html/reference.md); template: [template.md](../../../templates/code/html/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

`.html` pages and fragments, server-rendered template output, and static site skeletons; component framework template syntax is excluded.

## Naming and layout

- File names are kebab-case (`order-detail.html`); `id` values combine module and purpose (`order-total`) and `class` values are semantic kebab-case names.
- Organize assets under `assets/{css,js,img,fonts}`, reference them with relative paths, and never use absolute URIs.

## Toolchain

| Stage | Command / configuration |
| ---- | ---- |
| lint | HTMLHint (`htmlhint "src/**/*.html"`), checking structure, attributes, and duplicate ids |
| validation | W3C Nu HTML Checker (`vnu --errors-only`), mandatory in CI |
| format | Prettier (one shared `--print-width`), with a single attribute-wrapping choice |

HTML has no type checking stage; equivalent protection comes from the validator plus structural conventions.

## Testing

- Assert accessibility and interactions with axe-core / Playwright; write end-to-end cases for form validation and progressive enhancement branches.

## Must

- One `<h1>` per page and no skipped heading levels; structure pages with `header` / `nav` / `main` / `section` / `article` / `footer` instead of overusing `div`.
- Every form control is associated with a `<label for>` (or has `aria-label`); every image has `alt` (use `alt=""` for decorative images) and icon buttons have an accessible name.
- Include all five essentials: `<!DOCTYPE html>`, `<html lang>`, `<meta charset>`, `<meta name="viewport">`, and `<title>`.

## Should

- Put content before script (progressive enhancement) so core functionality still works without JS; load scripts with `defer` and styles through relative links instead of `@import`; prefer native `button` / `details` / `dialog` for interactive controls rather than reproducing them with `div` plus `role`.

## Prohibited

- Images without `alt`, form controls without labels, `tabindex` greater than `0`, duplicate `id` values, `placeholder` used as a label, and inline `onclick`.
