
package tools;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.sun.management.ThreadMXBean;

public class Benchmark {

    private static final long TIME_LIMIT = 5;
    private static final ThreadMXBean MEMORY_BEAN = createMemoryBean();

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
        private final long allocatedBytes;
        private final boolean timedOut;

        public BenchmarkResult(
                String algorithmName,
                int eventCount,
                int selectedCount,
                int trial,
                double executionTime,
                long allocatedBytes,
                boolean timedOut) {

            this.algorithmName = algorithmName;
            this.eventCount = eventCount;
            this.selectedCount = selectedCount;
            this.trial = trial;
            this.executionTime = executionTime;
            this.allocatedBytes = allocatedBytes;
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

        public long getAllocatedBytes() {
            return allocatedBytes;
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

        Future<RunMeasurement> future = executor.submit(() -> {
            List<Event> algorithmInput = new ArrayList<>(events);
            long threadId = Thread.currentThread().getId();
            long allocatedBefore = getAllocatedBytes(threadId);
            long startTime = System.nanoTime();
            List<Event> selected = algorithm.run(algorithmInput);
            long executionTime = System.nanoTime() - startTime;
            long allocatedAfter = getAllocatedBytes(threadId);
            long allocatedBytes = allocatedBefore < 0 || allocatedAfter < 0
                ? -1 : allocatedAfter - allocatedBefore;
            return new RunMeasurement(selected.size(), executionTime, allocatedBytes);
        });

        try {

                RunMeasurement measurement =
                    future.get(TIME_LIMIT, TimeUnit.MINUTES);

            return new BenchmarkResult(
                    name,
                    events.size(),
                    measurement.selectedCount,
                    trial,
                    measurement.executionTimeNanos / 1_000_000.0,
                    measurement.allocatedBytes,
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
                    -1,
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

    private static ThreadMXBean createMemoryBean() {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        if (!(bean instanceof ThreadMXBean)) {
            return null;
        }

        ThreadMXBean allocationBean = (ThreadMXBean) bean;
        if (!allocationBean.isThreadAllocatedMemorySupported()) {
            return null;
        }

        try {
            if (!allocationBean.isThreadAllocatedMemoryEnabled()) {
                allocationBean.setThreadAllocatedMemoryEnabled(true);
            }
            return allocationBean;
        } catch (SecurityException | UnsupportedOperationException e) {
            return null;
        }
    }

    private static long getAllocatedBytes(long threadId) {
        return MEMORY_BEAN == null ? -1 : MEMORY_BEAN.getThreadAllocatedBytes(threadId);
    }

    private static class RunMeasurement {
        private final int selectedCount;
        private final long executionTimeNanos;
        private final long allocatedBytes;

        private RunMeasurement(int selectedCount, long executionTimeNanos, long allocatedBytes) {
            this.selectedCount = selectedCount;
            this.executionTimeNanos = executionTimeNanos;
            this.allocatedBytes = allocatedBytes;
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

    public static double calculateAverageAllocatedBytes(
            List<BenchmarkResult> results) {
        double total = 0;
        int count = 0;

        for (BenchmarkResult result : results) {
            if (!result.isTimedOut() && result.getAllocatedBytes() >= 0) {
                total += result.getAllocatedBytes();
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
                    "Algorithm,Event Count,Trial,Selected Events,Time (ms),Allocated Bytes,Status"
            );

            for (BenchmarkResult result : results) {

                writer.printf(
                        "%s,%d,%d,%d,%.3f,%d,%s%n",
                        result.getAlgorithmName(),
                        result.getEventCount(),
                        result.getTrial(),
                        result.getSelectedCount(),
                        result.getExecutionTime(),
                        result.getAllocatedBytes(),
                        result.isTimedOut() ? "TIMEOUT" : "COMPLETED"
                );
            }
        }
    }
}
