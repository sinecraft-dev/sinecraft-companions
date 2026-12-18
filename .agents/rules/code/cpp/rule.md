# rule

Knowledge base: [reference.md](../../../references/code/cpp/reference.md); template: [template.md](../../../templates/code/cpp/template.md); comment skeleton: [comment/template.md](../../../templates/code/comment/template.md)

## Scope

Library and executable targets on C++20+, built with CMake (`>= 3.20`).

- Knowledge base: [reference.md](../../../references/code/cpp/reference.md)
- Template: [template.md](../../../templates/code/cpp/template.md)

## Naming and layout

- Layout: public headers in `include/<project>/`, implementations in `src/`, tests in `tests/`.
- Headers are `snake_case.hpp` and implementations `snake_case.cpp`; types use `PascalCase`; functions and variables use `snake_case`.
- Use `#pragma once` for header guards, and declare `target_include_directories` explicitly on every library target.

## Toolchain

- Stay target-based in CMake: `add_library` plus `target_link_libraries`, never global `include_directories`.
- Enable `-Wall -Wextra -Wpedantic -Werror` (`/W4 /WX` on MSVC).
- Build debug and CI with `-fsanitize=address,undefined`, and add `-fsanitize=thread` where relevant.

## Testing

- GoogleTest: `TEST(<Fixture>, <Behavior>_<Condition>)`, pulled in via `FetchContent` or `find_package`.
- Cover RAII release paths and error branches; never depend on the real network or on timing.

## Must

- Manage resources with RAII: containers, `std::unique_ptr`, and types with custom destructors instead of manual `new` / `delete`.
- Transfer ownership with `std::unique_ptr`; use raw pointers or `std::reference_wrapper` only for non-owning observation.
- Keep public headers self-contained: they must compile alone with every required include present.

## Should

- Take `const T&` or `std::string_view` parameters to avoid copies, and use `constexpr` / `consteval` for compile-time-resolvable conditions.

## Prohibited

- Raw `new` / `delete`, and mixing `malloc` with `free`.
- `using namespace std;` in headers, and defining non-inline functions in headers.
- Ignoring `-Werror` diagnostics or bypassing the type system with `reinterpret_cast`.
