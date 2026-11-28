# AI Use Log

**AI tools used:** Claude (Anthropic) as tutor, reviewer and assistant; the AI agent in
Antigravity IDE to generate the initial project from a prompt.

## Initial goal

Understand the assignment and build a Java 21 Maven project with two Stream pipelines:
the top 3 open incidents (priority descending, ties by id ascending) and the total
priority of open incidents, verified with JUnit 5 tests, plus a written report and a
video defense.

## Relevant prompts

1. "What do I have to do in this assignment?" (pasted the Moodle instructions)
2. "Give me the prompt to create the new project with everything needed" — I used the
   generated prompt to create the project structure, code, tests and documents.
3. "Check if the project in my folder is already done" — the AI reviewed the code and
   compared the results with the expected values.
4. "Take screenshots of the files and the tests and generate a .docx report" (later with
   the ESPE / APA 7 template) — the AI ran the tests, took the screenshots and built the report.
5. "Give me a script for the video, with the files and commands to show."

## Suggestion used

- `sorted(Comparator.comparingInt(Incidencia::prioridad).reversed().thenComparing(Incidencia::id))`
  before `limit(3)` for the top 3, and `mapToInt(Incidencia::prioridad).sum()` for the
  total, which returns 0 for an empty stream.
- Refactoring suggested during review: shared constants `IS_OPEN`, `PRIORITY_DESC_THEN_ID`
  and `TOP_LIMIT`, plus `Objects.requireNonNull` with a new test for a null list.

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

- The refactoring did not make the code faster: the benchmark showed no consistent
  difference between the original and the optimized version, so I kept it only for
  readability and robustness, not for performance.
- A bounded-heap (PriorityQueue) top-k approach was considered and rejected, because the
  assignment requires using `sorted` and `limit`.
- The AI could not run the tests at first because Maven was not installed; Maven 3.9.9
  had to be installed before running `mvn test`.