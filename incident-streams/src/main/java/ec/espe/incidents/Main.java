package ec.espe.incidents;

import java.util.List;

/**
 * Entry point that runs both reports over the reference dataset.
 * This is the only class in the project that prints to the console.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        List<Incidencia> incidents = List.of(
                new Incidencia("INC-004", "ABIERTA", 4),
                new Incidencia("INC-002", "CERRADA", 5),
                new Incidencia("INC-005", "ABIERTA", 3),
                new Incidencia("INC-003", "ABIERTA", 4),
                new Incidencia("INC-001", "ABIERTA", 5)
        );

        System.out.println("Top 3 open incidents by priority: "
                + IncidentReport.topThreeOpenIds(incidents));
        System.out.println("Total priority of open incidents: "
                + IncidentReport.totalOpenPriority(incidents));
    }
}
