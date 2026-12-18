# reference

- Rule: [rule.md](../../../rules/code/java/rule.md)

## Authoritative sources

- Java SE API documentation (`java.util`, `java.util.concurrent`, `java.time`)
- Java Language Specification (JLS) and JDK Enhancement Proposals (JEP)
- Maven and Gradle official documentation; JUnit 5 user guide
- Checkstyle and SpotBugs rule sets

## Key concepts

| Concept | Key point |
| ---- | ---- |
| Packages and modules | Packages manage namespaces; `module-info` manages dependencies and exports |
| Immutable objects | Every field is `final`; state never changes after construction |
| Exception hierarchy | Checked exceptions model recoverable external faults; runtime exceptions model programming errors |
| Virtual threads | Lightweight threads since JDK 21; write blocking code as if for a thread pool |

- Maintain `equals` / `hashCode` / `toString` together; `record` generates them.

## Common pitfalls

- Using a mutable object as a `HashMap` key, which becomes unreachable after mutation.
- Returning from `finally`, which swallows exceptions from the `try` block.
- Unbounded thread pools or raw `new Thread`, with no backpressure and no shutdown path.
- Dependency versions scattered across modules, making transitive conflicts hard to trace.

## Ecosystem

- Testing: JUnit 5, AssertJ, Mockito, Testcontainers
- Quality: Checkstyle, SpotBugs, Error Prone, JaCoCo
- Runtime: Spring Boot, Jackson, SLF4J + Logback
