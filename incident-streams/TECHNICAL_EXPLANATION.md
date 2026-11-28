# Technical Explanation

Both reports start from `incidents.stream()`, so the **source** is the `List<Incidencia>`
received as a parameter. The stream never copies or reorders that list.

## Pipeline 1: top three open ids

```java
incidents.stream()
        .filter(IS_OPEN)               // IS_OPEN = i -> OPEN.equals(i.estado())
        .sorted(PRIORITY_DESC_THEN_ID) // comparingInt(prioridad).reversed().thenComparing(id)
        .limit(TOP_LIMIT)              // TOP_LIMIT = 3
        .map(Incidencia::id)
        .toList();
```

- **Source:** `incidents.stream()`.
- **Intermediate operations:** `filter` (keep `"ABIERTA"`), `sorted` (priority descending,
  then id ascending), `limit(3)`, and `map` (extract the id). They are lazy and only
  describe the work.
- **Terminal operation:** `toList()`. It triggers traversal and produces the result.

## Pipeline 2: total open priority

```java
incidents.stream()
        .filter(IS_OPEN)
        .mapToInt(Incidencia::prioridad)
        .sum();
```

- **Source:** `incidents.stream()`.
- **Intermediate operations:** `filter` (keep open incidents) and `mapToInt`
  (priority as an `int`).
- **Terminal operation:** `sum()`. If no incident survives the filter, the sum is `0`.

## Lazy evaluation

Intermediate operations do nothing on their own. No incident is read until the terminal
operation runs. `filter`, `map`, and `limit` can process elements one at a time, but
`sorted` is **stateful**: it must consume every open incident before it can emit the first
one, because the last element read could belong at the front. `limit(3)` is also
short-circuiting, so after sorting it only requests three elements from the sorted stream.

## What if `limit(3)` runs before `sorted`?

If the order were `filter → limit(3) → sorted`, `limit` would keep the first three open
incidents in **list order**: `INC-004`, `INC-005`, `INC-003`. Sorting those three by
priority would only reorder them, giving `INC-003`, `INC-004`, `INC-005`. `INC-001`
(priority 5) would never be considered, so the result would be wrong. Order matters:
filter, then sort the whole open set, then limit.

## Complexity

Let `n` = total incidents and `m` = open incidents.

- **Top three:** `filter` is `O(n)`, `sorted` is `O(m log m)`, `limit`, `map`, and
  `toList` are `O(1)`/`O(3)`. Time is `O(n + m log m)`. Extra space is `O(m)` for the
  sorted buffer (the result itself holds at most three ids).
- **Sum:** one pass with `filter` and `mapToInt` is `O(n)`. Extra space is `O(1)`;
  `sum()` keeps a single accumulator.
