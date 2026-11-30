# AI Usage Log

**AI tools used:** Claude (Anthropic) as a tutor, reviewer, and assistant; the AI ​​agent in Antigravity IDE to generate the initial project from a prompt.

## Initial Objective

Understand the task and develop a Java 21 project using Maven that includes two Stream pipelines:
retrieving the 3 most relevant open incidents (sorted by descending priority, with ties broken by ascending ID)
and calculating the total priority of all open incidents. The implementation is verified through JUnit 5 tests,
complemented by a written report and a video presentation.

## Relevant Prompts

1. "Provide me with a prompt to create a new project with everything required" — I used the generated prompt to structure the project, develop the code, implement the tests, and draft the documentation.

2. "Explain the project code to me and help me understand how it works" — I received explanations regarding the logic, structure, and functionality of the files, as well as assistance in drafting certain parts of the project.

3. "Provide a script for the video, indicating which files and commands to show" — I obtained a guide for the video presentation, specifying which files to display, which commands to execute, and which aspects of the project to highlight during the presentation.

## Implemented Suggestions

- `sorted(Comparator.comparingInt(Issue::priority).reversed().thenComparing(Issue::id))`
used before `limit(3)` to retrieve the top 3 incidents; and `mapToInt(Issue::priority).sum()`
used to calculate the total (which returns 0 if the stream is empty). - Refactoring suggested during review: definition of shared constants (`IS_OPEN`, `PRIORITY_DESC_THEN_ID`, and `TOP_LIMIT`), along with the inclusion of `Objects.requireNonNull` and a new test case for a null list.

## Verification

- **Automated tests:** Execution of `mvn test` via `IncidentReportTest` (7 test cases passed). - **Edge cases covered:**
- Standard reference dataset matching the expected result (`[INC-001, INC-003, INC-004]` with a total priority of `16`).
- Empty list, returning empty results and `0`.
- Lists containing only closed (`CLOSED`) incidents.
- Tie-breaking for the third position among items with the same priority (`INC-010` vs. `INC-002`).
- Defensive checks confirming that a `NullPointerException` is thrown when `null` arguments are provided, and ensuring the original input list remains unchanged (`copyBefore` is equal to `incidents` after execution).
- **Runtime execution:** Verified that `mvn compile exec:java` produces the exact expected results in the console.

## Changes made

- Extracted static constants and shared lambda expression definitions (`OPEN`, `TOP_LIMIT`, `IS_OPEN`, and the composite comparator `PRIORITY_DESC_THEN_ID`) to avoid recreating comparator or predicate objects with every method invocation.
- Added explicit parameter validation using `Objects.requireNonNull(...)`, including descriptive exception messages.
- Marked `IncidentReport` as a `final` class with a `private` constructor, reinforcing its role as a utility class. - Test names have been refined using descriptive `@DisplayName` annotations, in accordance with project standards.

## Limitations or discarded suggestions

- The refactoring did not improve code speed: performance benchmarks showed no consistent differences between the original and optimized versions; therefore, the changes were kept solely for the sake of readability and robustness, not for performance.
- An approach using a bounded heap data structure (`PriorityQueue`) to retrieve the top-k elements was considered but ultimately discarded, as the requirements specified the use of `sorted` and `limit`.
- Initially, the AI ​​could not execute the tests because Maven was not installed; it was necessary to install Maven 3.9.9 before running `mvn test`.