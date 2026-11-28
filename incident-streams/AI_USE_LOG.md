# AI Use Log

Complete every section in your own words before submitting. Describe what you actually
did, not what the tool did.

## Initial goal

Build and verify pure, stream-based reporting methods in Java 21 over an immutable incident collection (`Incidencia`) to retrieve the top 3 open incidents sorted by priority descending (breaking ties with ascending id) and calculate total open incident priority without modifying input collections or performing side effects.

## Relevant prompts

1. "How can I implement a clean Java Stream pipeline to filter open incidents, sort them by priority descending with a tie-breaker by ID ascending, and limit to top 3 without mutating the original list?"
2. "How do I optimize the sum of integer priorities in a stream pipeline avoiding unnecessary boxing/unboxing overhead?"
3. "Generate JUnit 5 test cases covering edge cases such as empty lists, tie-breakers for the 3rd spot, all closed incidents, null checks, and immutability validation."

## Suggestion used

In `ec.espe.incidents.IncidentReport`, adopted the AI suggestion for structuring `topThreeOpenIds(List<Incidencia> incidents)` and `totalOpenPriority(List<Incidencia> incidents)`:
- In `topThreeOpenIds`, using `.sorted(Comparator.comparingInt(Incidencia::prioridad).reversed().thenComparing(Incidencia::id))` followed by `.limit(TOP_LIMIT)` and `.toList()`.
- In `totalOpenPriority`, using `.mapToInt(Incidencia::prioridad).sum()` instead of generic `map` and `reduce` or `Collectors.summingInt`, which efficiently uses primitive `IntStream` arithmetic and handles an empty stream naturally by returning `0`.

## How I verified it

- **Automated testing:** Executed `mvn test` running `IncidentReportTest` (7 test cases passing).
- **Edge cases covered:**
  - Standard reference dataset matching expected output (`[INC-001, INC-003, INC-004]` and total priority `16`).
  - Empty list returning empty results and `0`.
  - Lists with only closed incidents (`CERRADA`).
  - Tie-breaking for third place between elements with equal priority (`INC-010` vs `INC-002`).
  - Defensive checks confirming `NullPointerException` on `null` arguments and asserting that the original input list remains unmutated (`copyBefore` equals `incidents` after execution).
- **Runtime execution:** Verified `mvn compile exec:java` produces exact expected console outputs.

## What I changed myself

- Extracted static constants and shared lambda definitions (`OPEN`, `TOP_LIMIT`, `IS_OPEN`, and the pre-composed `PRIORITY_DESC_THEN_ID` comparator) to prevent recreating comparator and predicate objects on every method invocation.
- Added explicit parameter validation using `Objects.requireNonNull(...)` with descriptive exception messages.
- Marked `IncidentReport` as a `final` class with a `private` constructor to enforce its utility-class semantics.
- Refined test names with descriptive `@DisplayName` annotations following project standards.

## One limitation or rejected suggestion

The AI initially suggested placing `.limit(3)` before `.sorted(...)` to "improve performance by only sorting 3 elements." This was rejected because `limit` before `sorted` would prematurely truncate the dataset according to encounter order rather than priority, discarding high-priority incidents that appear later in the stream. To produce the true top 3 highest-priority items, `sorted` must remain a stateful intermediate operation that processes all filtered open items before `limit` is applied.
