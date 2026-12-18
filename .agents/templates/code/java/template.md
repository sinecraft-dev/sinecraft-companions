# template

## Purpose

Use when adding a service class at `src/main/java/<reverse_domain>/<module>/<TypeName>.java`.

- Rule: [rule.md](../../../rules/code/java/rule.md)

## Skeleton

```java
package <reverse_domain>.<module>;

import java.util.Objects;

/** <One-line responsibility of the type>. */
public final class <TypeName> {
    private final <DependencyInterface> <dependencyField>;

    public <TypeName>(<DependencyInterface> <dependencyField>) {
        this.<dependencyField> = Objects.requireNonNull(<dependencyField>, "<dependencyField>");
    }

    /** <One-line responsibility of the method>: throws `IllegalArgumentException` on invalid input. */
    public <ReturnType> <methodName>(<ParameterType> <parameter>) {
        return <result>;
    }
}
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<reverse_domain>` | For example `com.example`, mapping one-to-one onto directories |
| `<TypeName>` | `PascalCase` noun; do not use an `*Impl` suffix |

## Filling guide

- Inject dependencies through the constructor and validate them for null; make fields `final` and never return internal mutable collections.
