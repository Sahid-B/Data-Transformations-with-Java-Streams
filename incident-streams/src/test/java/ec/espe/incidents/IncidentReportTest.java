package ec.espe.incidents;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncidentReportTest {

    private static List<Incidencia> referenceDataset() {
        return List.of(
                new Incidencia("INC-004", "ABIERTA", 4),
                new Incidencia("INC-002", "CERRADA", 5),
                new Incidencia("INC-005", "ABIERTA", 3),
                new Incidencia("INC-003", "ABIERTA", 4),
                new Incidencia("INC-001", "ABIERTA", 5)
        );
    }

    @Test
    @DisplayName("Reference dataset returns the exact top 3 ids in order and a total of 16")
    void referenceDatasetReturnsExpectedResults() {
        List<Incidencia> incidents = referenceDataset();

        assertEquals(List.of("INC-001", "INC-003", "INC-004"),
                IncidentReport.topThreeOpenIds(incidents));
        assertEquals(16, IncidentReport.totalOpenPriority(incidents));
    }

    @Test
    @DisplayName("An empty list returns an empty top 3 and a total of 0")
    void emptyListReturnsEmptyTopThreeAndZeroTotal() {
        List<Incidencia> incidents = List.of();

        assertEquals(List.of(), IncidentReport.topThreeOpenIds(incidents));
        assertEquals(0, IncidentReport.totalOpenPriority(incidents));
    }

    @Test
    @DisplayName("A list with only closed incidents returns an empty top 3 and a total of 0")
    void onlyClosedIncidentsReturnEmptyTopThreeAndZeroTotal() {
        List<Incidencia> incidents = List.of(
                new Incidencia("INC-001", "CERRADA", 5),
                new Incidencia("INC-002", "CERRADA", 3)
        );

        assertEquals(List.of(), IncidentReport.topThreeOpenIds(incidents));
        assertEquals(0, IncidentReport.totalOpenPriority(incidents));
    }

    @Test
    @DisplayName("Fewer than three open incidents returns only those open, in the correct order")
    void fewerThanThreeOpenIncidentsReturnsOnlyTheOpenOnes() {
        List<Incidencia> incidents = List.of(
                new Incidencia("INC-002", "ABIERTA", 2),
                new Incidencia("INC-001", "ABIERTA", 5),
                new Incidencia("INC-003", "CERRADA", 9)
        );

        assertEquals(List.of("INC-001", "INC-002"),
                IncidentReport.topThreeOpenIds(incidents));
        assertEquals(7, IncidentReport.totalOpenPriority(incidents));
    }

    @Test
    @DisplayName("A tie for third place lets the lower id enter the top 3")
    void tieForThirdPlaceLetsTheLowerIdEnter() {
        List<Incidencia> incidents = List.of(
                new Incidencia("INC-001", "ABIERTA", 5),
                new Incidencia("INC-010", "ABIERTA", 3),
                new Incidencia("INC-002", "ABIERTA", 3),
                new Incidencia("INC-004", "ABIERTA", 4)
        );

        assertEquals(List.of("INC-001", "INC-004", "INC-002"),
                IncidentReport.topThreeOpenIds(incidents));
    }

    @Test
    @DisplayName("The input list is not modified by either report")
    void inputListIsNotModified() {
        List<Incidencia> incidents = new ArrayList<>(referenceDataset());
        List<Incidencia> copyBefore = new ArrayList<>(incidents);

        IncidentReport.topThreeOpenIds(incidents);
        IncidentReport.totalOpenPriority(incidents);

        assertEquals(copyBefore, incidents);
    }

    @Test
    @DisplayName("A null list is rejected with a clear NullPointerException")
    void nullListIsRejected() {
        assertThrows(NullPointerException.class, () -> IncidentReport.topThreeOpenIds(null));
        assertThrows(NullPointerException.class, () -> IncidentReport.totalOpenPriority(null));
    }
}
