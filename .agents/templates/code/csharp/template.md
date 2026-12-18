# template

## Purpose

Use when adding a service class at `src/<Product>.<Module>/<TypeName>.cs`.

- Rule: [rule.md](../../../rules/code/csharp/rule.md)

## Skeleton

```csharp
namespace <Namespace>;

/// <summary><One-line responsibility of the type>.</summary>
public sealed class <TypeName>(<DependencyInterface> <dependency>)
{
    /// <summary><One-line responsibility of the method>.</summary>
    public async Task<<ReturnType>> <MethodName>Async(<ParameterType> <parameter>, CancellationToken cancellationToken)
    {
        ArgumentNullException.ThrowIfNull(<parameter>);
        var result = await <dependency>.<Call>Async(<parameter>, cancellationToken).ConfigureAwait(false);
        return result;
    }
}
```

## Placeholders

| Placeholder | Meaning |
| ---- | ---- |
| `<Namespace>` | `<Product>.<Module>`, declared with a file-scoped namespace |
| `<TypeName>` | `PascalCase` noun; avoid `Helper` / `Manager` |

## Filling guide

- Inject only interface dependencies through the primary constructor; expose no mutable public fields.
- Guard parameters first, then call collaborators.
