
package tools;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class Benchmark {

    private static final long TIME_LIMIT = 5;

    // Common interface for both algorithms
    @FunctionalInterface
    public interface Algorithm {
        List<Event> run(List<Event> events);
    }

    // Stores one benchmark result
    public static class BenchmarkResult {

        private final String algorithmName;
        private final int eventCount;
        private final int selectedCount;
        private final int trial;
        private final double executionTime;
        private final boolean timedOut;

        public BenchmarkResult(
                String algorithmName,
                int eventCount,
                int selectedCount,
                int trial,
                double executionTime,
                boolean timedOut) {

            this.algorithmName = algorithmName;
            this.eventCount = eventCount;
            this.selectedCount = selectedCount;
            this.trial = trial;
            this.executionTime = executionTime;
            this.timedOut = timedOut;
        }

        public String getAlgorithmName() {
            return algorithmName;
        }

        public int getEventCount() {
            return eventCount;
        }

        public int getSelectedCount() {
            return selectedCount;
        }

        public int getTrial() {
            return trial;
        }

        public double getExecutionTime() {
            return executionTime;
        }

        public boolean isTimedOut() {
            return timedOut;
        }
    }

    // Runs one algorithm with a timeout
    private static BenchmarkResult runSingle(
            String name,
            Algorithm algorithm,
            List<Event> events,
            int trial) {

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        long startTime = System.nanoTime();

        Future<List<Event>> future = executor.submit(
                () -> algorithm.run(new ArrayList<>(events))
        );

        try {

            List<Event> selected =
                    future.get(TIME_LIMIT, TimeUnit.MINUTES);

            long endTime = System.nanoTime();

            double time =
                    (endTime - startTime) / 1_000_000.0;

            return new BenchmarkResult(
                    name,
                    events.size(),
                    selected.size(),
                    trial,
                    time,
                    false
            );

        } catch (TimeoutException e) {

            future.cancel(true);

            return new BenchmarkResult(
                    name,
                    events.size(),
                    -1,
                    trial,
                    TIME_LIMIT * 60_000.0,
                    true
            );

        } catch (ExecutionException e) {

            throw new RuntimeException(
                    name + " failed: " + e.getCause()
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "Benchmark interrupted.", e
            );

        } finally {

            executor.shutdownNow();
        }
    }

    // Runs multiple trials
    public static List<BenchmarkResult> runBenchmark(
            String name,
            Algorithm algorithm,
            List<Event> events,
            int trials) {

        List<BenchmarkResult> results = new ArrayList<>();

        BenchmarkResult warmup = runSingle(name, algorithm, events, 0);
        if (warmup.isTimedOut()) {
            return results;
        }

        for (int i = 1; i <= trials; i++) {

            BenchmarkResult result =
                    runSingle(name, algorithm, events, i);

            results.add(result);

            if (result.isTimedOut()) {
                break;
            }
        }

        return results;
    }

    // Calculates average execution time, excluding timed-out trials
    public static double calculateAverage(
            List<BenchmarkResult> results) {

        double total = 0;
        int count = 0;

        for (BenchmarkResult result : results) {
            if (!result.isTimedOut()) {
                total += result.getExecutionTime();
                count++;
            }
        }

        return count == 0 ? -1 : total / count;
    }

    // Exports results to CSV
    public static void exportToCSV(
            List<BenchmarkResult> results,
            String filePath) throws IOException {

        try (PrintWriter writer =
                     new PrintWriter(new FileWriter(filePath))) {

            writer.println(
                    "Algorithm,Event Count,Trial,Selected Events,Time (ms),Status"
            );

            for (BenchmarkResult result : results) {

                writer.printf(
                        "%s,%d,%d,%d,%.3f,%s%n",
                        result.getAlgorithmName(),
                        result.getEventCount(),
                        result.getTrial(),
                        result.getSelectedCount(),
                        result.getExecutionTime(),
                        result.isTimedOut() ? "TIMEOUT" : "COMPLETED"
                );
            }
        }
    }
}
