# template

Rule: [rule.md](../../../rules/code/html/rule.md)

## Purpose

Add an accessible page skeleton: the five meta essentials, landmark structure, and a labeled form. Replace `<page-title>`, `<page-name>`, `<field-name>`, and `<description>`.

## Skeleton

```html
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><page-title></title>
  <link rel="stylesheet" href="assets/css/base.css">
</head>
<body>
  <main id="main"><h1><page-title></h1>
    <form action="/<page-name>" method="post">
      <label for="<field-name>"><description></label>
      <input id="<field-name>" name="<field-name>" type="text" required>
      <button type="submit">Submit</button>
    </form>
  </main>
</body>
</html>
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<page-title>` / `<page-name>` | Standalone readable title; the file name and the form `action` base name |
| `<field-name>` / `<description>` | Form field name (also used as `id` / `name` / `for`) and its visible label text |

## Filling guide

- Reference styles and scripts through relative paths and add `defer` to `script`; add `header` / `nav` / `footer` as needed; prefer native elements for interactive controls and add `aria-*` plus keyboard handling when customizing.
