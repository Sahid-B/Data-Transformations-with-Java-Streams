package ec.espe.incidents;

/**
 * Immutable representation of an incident.
 *
 * @param id        unique incident identifier
 * @param estado    current state, for example "ABIERTA" or "CERRADA"
 * @param prioridad priority value, higher means more urgent
 */
public record Incidencia(String id, String estado, int prioridad) {
}
