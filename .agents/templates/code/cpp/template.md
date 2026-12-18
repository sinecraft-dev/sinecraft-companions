# template

## Purpose

Use when adding a new pair of `include/<project>/<header>.hpp` and `src/<header>.cpp`.

- Rule: [rule.md](../../../rules/code/cpp/rule.md)

## Skeleton

```cpp
#pragma once
#include <memory>
#include <string_view>
namespace <project> {

/// <One-line responsibility of the type>.
class <TypeName> {
public:
    explicit <TypeName>(std::unique_ptr<<Collaborator>> <collaborator>);
    ~<TypeName>();
    <TypeName>(const <TypeName>&) = delete;
    <TypeName>& operator=(const <TypeName>&) = delete;
    <ReturnType> <methodName>(std::string_view <parameter>) const;

private:
    std::unique_ptr<<Collaborator>> <collaborator>_;
};
}  // namespace <project>
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<project>` | Top-level namespace matching `include/<project>/` |
| `<collaborator>` | Member variable in `snake_case` with a trailing `_` |

## Filling guide

- Define the destructor in the source file; mark single-argument constructors `explicit` and delete copy semantics explicitly.
