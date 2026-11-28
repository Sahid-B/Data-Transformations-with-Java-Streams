import ec.espe.incidents.Incidencia;
import ec.espe.incidents.IncidentReport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Small timing harness: run with  java -cp incident-streams/target/classes benchmark/Benchmark.java */
public class Benchmark {

    /** Original version: comparator and lambda rebuilt on every call. */
    static List<String> topThreeOriginal(List<Incidencia> incidents) {
        return incidents.stream()
                .filter(incident -> "ABIERTA".equals(incident.estado()))
                .sorted(Comparator.comparingInt(Incidencia::prioridad).reversed()
                        .thenComparing(Incidencia::id))
                .limit(3)
                .map(Incidencia::id)
                .toList();
    }

    /** Wrong order on purpose: limit(3) before sorted. */
    static List<String> limitBeforeSorted(List<Incidencia> incidents) {
        return incidents.stream()
                .filter(incident -> "ABIERTA".equals(incident.estado()))
                .limit(3)
                .sorted(Comparator.comparingInt(Incidencia::prioridad).reversed()
                        .thenComparing(Incidencia::id))
                .map(Incidencia::id)
                .toList();
    }

    static List<Incidencia> data(int n, long seed) {
        Random r = new Random(seed);
        List<Incidencia> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String estado = r.nextInt(10) < 7 ? "ABIERTA" : "CERRADA";
            list.add(new Incidencia(String.format("INC-%07d", i), estado, 1 + r.nextInt(5)));
        }
        return List.copyOf(list);
    }

    interface Task { Object run(); }

    static double medianMs(Task t, int warmup, int runs) {
        for (int i = 0; i < warmup; i++) t.run();
        double[] ms = new double[runs];
        for (int i = 0; i < runs; i++) {
            long s = System.nanoTime();
            t.run();
            ms[i] = (System.nanoTime() - s) / 1_000_000.0;
        }
        Arrays.sort(ms);
        return ms[runs / 2];
    }

    public static void main(String[] args) {
        List<Incidencia> ref = List.of(
                new Incidencia("INC-004", "ABIERTA", 4),
                new Incidencia("INC-002", "CERRADA", 5),
                new Incidencia("INC-005", "ABIERTA", 3),
                new Incidencia("INC-003", "ABIERTA", 4),
                new Incidencia("INC-001", "ABIERTA", 5));
        System.out.println("== Order of operations (reference dataset) ==");
        System.out.println("filter -> sorted -> limit(3): " + IncidentReport.topThreeOpenIds(ref));
        System.out.println("filter -> limit(3) -> sorted: " + limitBeforeSorted(ref));
        System.out.println();
        System.out.println("== Median time in ms (10 warm-up, 21 measured runs, ~70% open) ==");
        System.out.printf("%-10s %-14s %-14s %-14s %-14s%n", "n", "top3 original", "top3 optim.", "sum (optim.)", "limit first");
        for (int n : new int[] {10_000, 100_000, 1_000_000}) {
            List<Incidencia> d = data(n, 42);
            double a = medianMs(() -> topThreeOriginal(d), 10, 21);
            double b = medianMs(() -> IncidentReport.topThreeOpenIds(d), 10, 21);
            double c = medianMs(() -> IncidentReport.totalOpenPriority(d), 10, 21);
            double e = medianMs(() -> limitBeforeSorted(d), 10, 21);
            System.out.printf("%-10d %-14.3f %-14.3f %-14.3f %-14.3f%n", n, a, b, c, e);
        }
        System.out.println();
        System.out.println("Java " + System.getProperty("java.version") + " | " + System.getProperty("os.name")
                + " | CPUs: " + Runtime.getRuntime().availableProcessors());
    }
}
