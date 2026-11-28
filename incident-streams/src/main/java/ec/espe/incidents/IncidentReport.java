package ec.espe.incidents;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Pure stream-based reports over a list of incidents.
 * No method in this class prints to the console or mutates the input list.
 */
public final class IncidentReport {

    /** State value that marks an incident as open. */
    public static final String OPEN = "ABIERTA";

    /** Maximum number of ids returned by the top report. */
    public static final int TOP_LIMIT = 3;

    /** Shared filter: one definition of "open" for both pipelines. */
    private static final Predicate<Incidencia> IS_OPEN =
            incident -> OPEN.equals(incident.estado());

    /** Priority descending, then id ascending. Built once, reused on every call. */
    private static final Comparator<Incidencia> PRIORITY_DESC_THEN_ID =
            Comparator.comparingInt(Incidencia::prioridad).reversed()
                    .thenComparing(Incidencia::id);

    private IncidentReport() {
    }

    /**
     * Returns the ids of the three open incidents with the highest priority.
     * Ties in priority are resolved by ascending id.
     *
     * @param incidents input incidents; it is never modified
     * @return up to three ids, already ordered
     * @throws NullPointerException if {@code incidents} is null
     */
    public static List<String> topThreeOpenIds(List<Incidencia> incidents) {
        Objects.requireNonNull(incidents, "incidents must not be null");
        return incidents.stream()              // source
                .filter(IS_OPEN)               // intermediate: keep open
                .sorted(PRIORITY_DESC_THEN_ID) // intermediate (stateful): priority desc, id asc
                .limit(TOP_LIMIT)              // intermediate (short-circuit): at most three
                .map(Incidencia::id)           // intermediate: id only
                .toList();                     // terminal
    }

    /**
     * Sums the priority of every open incident.
     *
     * @param incidents input incidents; it is never modified
     * @return the sum, or 0 when there are no open incidents
     * @throws NullPointerException if {@code incidents} is null
     */
    public static int totalOpenPriority(List<Incidencia> incidents) {
        Objects.requireNonNull(incidents, "incidents must not be null");
        return incidents.stream()              // source
                .filter(IS_OPEN)               // intermediate: keep open
                .mapToInt(Incidencia::prioridad) // intermediate: priority as int
                .sum();                        // terminal
    }
}
