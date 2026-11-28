# incident-streams

Small Java 21 project that builds two reports over synthetic incident data using the
Java Streams API. It has no database and no REST layer: the only data source is the
reference dataset created in `Main`.

## Requirements

- JDK 21 (or newer, compiled with `--release 21`)
- Apache Maven 3.9+

## Build and test

```bash
mvn test
```

This compiles the project and runs the JUnit 5 test suite. A successful run ends with
`BUILD SUCCESS`.

## Run the application

```bash
mvn compile exec:java -Dexec.mainClass=ec.espe.incidents.Main
```

or, because the main class is already configured in `pom.xml`:

```bash
mvn compile exec:java
```

### Expected output

```text
Top 3 open incidents by priority: [INC-001, INC-003, INC-004]
Total priority of open incidents: 16
```

## Reference dataset

| id      | estado  | prioridad |
|---------|---------|-----------|
| INC-004 | ABIERTA | 4         |
| INC-002 | CERRADA | 5         |
| INC-005 | ABIERTA | 3         |
| INC-003 | ABIERTA | 4         |
| INC-001 | ABIERTA | 5         |

Open incidents are ordered by priority descending, then by id ascending:
`INC-001` (5), `INC-003` (4), `INC-004` (4), `INC-005` (3). The top three are
`INC-001`, `INC-003`, `INC-004`, and the priority sum is `5 + 4 + 4 + 3 = 16`.

## Project structure

```text
incident-streams/
├── pom.xml
├── README.md
├── TECHNICAL_EXPLANATION.md
├── AI_USE_LOG.md
├── VIDEO_SCRIPT.md
└── src/
    ├── main/java/ec/espe/incidents/
    │   ├── Incidencia.java
    │   ├── IncidentReport.java
    │   └── Main.java
    └── test/java/ec/espe/incidents/
        └── IncidentReportTest.java
```

## Video defense

Video defense (English): https://drive.google.com/drive/folders/1PV8Ndff-7fN-MAC9xKIIu4a2QAQHCz0J?usp=sharing
