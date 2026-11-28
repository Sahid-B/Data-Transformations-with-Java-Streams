# Video Script (~4 minutes)

Speak slowly and keep the code visible. Suggested total: 4:00.

## 1. Intro (0:00 - 0:25)

**Say:** "Hello, this is my incident-streams project. It uses Java 21, Maven, and JUnit 5.
The project has no database and no REST API. It works with a small synthetic dataset of
incidents, and it builds two reports with Java Streams: the top three open incidents and
the total priority of open incidents."

**Show:** the project tree in IntelliJ, then `README.md` with the expected output.

## 2. Top three pipeline and the id tie-break (0:25 - 1:25)

**Show:** `IncidentReport.topThreeOpenIds`.

**Say:** "The source is `incidents.stream()`. First, `filter` keeps only incidents whose
state is `ABIERTA`. Then `sorted` orders by priority descending. When two priorities are
equal, `thenComparing` orders by id ascending, so the lower id wins. `limit(3)` keeps
three, `map` extracts the id, and `toList` is the terminal operation that runs everything.
With the reference data the result is INC-001, INC-003, INC-004."

**Show:** point at each line while naming it: source, intermediate operations, terminal
operation.

## 3. Sum pipeline (1:25 - 2:05)

**Show:** `IncidentReport.totalOpenPriority`.

**Say:** "This is a separate pipeline. It filters open incidents, maps each one to its
priority with `mapToInt`, and calls `sum`. If there are no open incidents, the sum is
zero. On the reference data, 5 plus 4 plus 4 plus 3 gives 16. Notice that neither method
prints anything: they only return values."

## 4. Running a test in IntelliJ (2:05 - 2:55)

**Show:** `IncidentReportTest`, then run `referenceDatasetReturnsExpectedResults` with the
green arrow. Open the test result panel.

**Say:** "This test checks the reference dataset. It asserts that the top three list is
exactly INC-001, INC-003, INC-004, in that order, using `assertEquals` with `List.of`.
It also asserts that the total is 16. The test passes, so the pipeline and the tie-break
behave as expected."

**Show:** optionally run the whole class and point at the green check marks.

## 5. `limit(3)` before `sorted` (2:55 - 3:35)

**Show:** the code, or a scratch copy with `limit(3)` moved above `sorted`.

**Say:** "Order matters. If `limit(3)` came before `sorted`, it would take the first three
open incidents in list order: INC-004, INC-005, INC-003. Sorting only those three would
give INC-003, INC-004, INC-005. INC-001, with priority 5, would never be considered, so
the answer would be wrong. `sorted` must see every open incident first."

## 6. Closing (3:35 - 4:00)

**Say:** "To summarize: the source feeds lazy intermediate operations, and the terminal
operation triggers the work. `sorted` is stateful, so it consumes all open incidents
before emitting. The top-three pipeline is O(n + m log m) in time and O(m) in extra space,
while the sum is O(n) time and O(1) extra space. Thank you for watching."

**Show:** `mvn test` finishing with `BUILD SUCCESS`, then stop the recording.
