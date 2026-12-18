# reference

- Rule: [rule.md](../../../rules/code/cpp/rule.md)

## Authoritative sources

- The ISO C++ standard (C++20 / C++23) and cppreference
- C++ Core Guidelines (resource management, ownership, interface design)
- CMake official documentation (target-based usage)
- GoogleTest and sanitizer documentation

## Key concepts

| Concept | Key point |
| ---- | ---- |
| RAII | Constructors acquire resources and destructors release them; the basis of exception safety |
| Smart pointers | `unique_ptr` owns exclusively; `shared_ptr` only shares lifetime |
| Header boundary | Declarations in headers, definitions in source files, to avoid ODR conflicts |
| ODR | One definition per entity for the whole program |

- Move semantics: `std::move` is only a cast; a moved-from object stays valid but unspecified.

## Common pitfalls

- `shared_ptr` cycles that leak; one side of the cycle should hold a `weak_ptr`.
- Returning a reference or pointer to a local object, producing a dangling reference.
- A header without `#pragma once`, causing duplicate definitions and link errors.
- Calling virtual functions during construction or destruction of a derived class, which lands on the base implementation.

## Ecosystem

- Testing: GoogleTest, Catch2, GoogleBenchmark
- Quality: clang-tidy, cppcheck, `-fsanitize=address,undefined`
- Runtime: `std::format`, `std::span`, `std::expected`, Abseil
