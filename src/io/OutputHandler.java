package io;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import tools.Benchmark;
import tools.Event;

public class OutputHandler {
    private static final int TIMELINE_WIDTH = 60;

    private OutputHandler() {
    }

    public static void printInput(List<Event> events) {
        printEventList("Initial Events", events);
    }

    public static void printSchedule(String algorithmName, List<Event> events) {
        printEventList(algorithmName + " Selected Schedule", events);
    }

    private static void printEventList(String title, List<Event> events) {
        System.out.println("\n=== " + title + " ===");
        if (events.isEmpty()) {
            System.out.println("No events.");
            return;
        }

        List<Event> ordered = new ArrayList<>(events);
        ordered.sort(Comparator.comparingInt(Event::getStart)
                .thenComparingInt(Event::getFinish));

        System.out.printf("%-10s %10s %10s%n", "Event", "Start", "Finish");
        System.out.println("--------------------------------");
        for (Event event : ordered) {
            System.out.printf("%-10s %10d %10d%n",
                    event.getId(), event.getStart(), event.getFinish());
        }

        printTimeline(ordered);
    }

    private static void printTimeline(List<Event> events) {
        int minStart = events.stream().mapToInt(Event::getStart).min().orElse(0);
        int maxFinish = events.stream().mapToInt(Event::getFinish).max().orElse(0);
        long span = (long) maxFinish - minStart;

        System.out.println("\nTimeline (each row is one event):");
        System.out.printf("%10s |%s|%n", "", "-".repeat(TIMELINE_WIDTH));
        for (Event event : events) {
            int barStart = (int) (((long) event.getStart() - minStart)
                    * TIMELINE_WIDTH / span);
            int barEnd = (int) ((((long) event.getFinish() - minStart)
                    * TIMELINE_WIDTH + span - 1) / span);
            barEnd = Math.max(barStart + 1, Math.min(TIMELINE_WIDTH, barEnd));

            StringBuilder bar = new StringBuilder(" ".repeat(barStart));
            bar.append("#".repeat(barEnd - barStart));
            System.out.printf("%10s |%-" + TIMELINE_WIDTH + "s| %d-%d%n",
                    event.getId(), bar, event.getStart(), event.getFinish());
        }
        System.out.printf("%10s %d%s%d%n", "", minStart,
                " ".repeat(TIMELINE_WIDTH - String.valueOf(minStart).length()
                        - String.valueOf(maxFinish).length()), maxFinish);
    }

    public static void printBenchmark(
            String algorithmName,
            List<Benchmark.BenchmarkResult> results) {
        System.out.println("\n=== " + algorithmName + " Benchmark ===");
        if (results.isEmpty()) {
            System.out.println("No measured trials completed.");
            return;
        }

        System.out.printf("%-8s %-14s %-16s %-12s %-18s%n",
                "Trial", "Events", "Selected Events", "Time (ms)", "Allocated (bytes)");
        for (Benchmark.BenchmarkResult result : results) {
            if (result.isTimedOut()) {
                System.out.printf("%-8d %-14d %-16s %-12s %-18s%n",
                        result.getTrial(), result.getEventCount(), "TIMEOUT", "TIMEOUT", "TIMEOUT");
            } else {
                String allocatedText = result.getAllocatedBytes() < 0
                        ? "N/A" : String.valueOf(result.getAllocatedBytes());
                System.out.printf("%-8d %-14d %-16d %-12.3f %-18s%n",
                        result.getTrial(), result.getEventCount(),
                        result.getSelectedCount(), result.getExecutionTime(), allocatedText);
            }
        }

        double average = Benchmark.calculateAverage(results);
        double averageAllocated = Benchmark.calculateAverageAllocatedBytes(results);
        if (average < 0) {
            System.out.println("Average: no completed trials");
        } else {
            System.out.printf("Average: %.3f ms | ", average);
            if (averageAllocated < 0) {
                System.out.println("allocated memory: unavailable");
            } else {
                System.out.printf("allocated memory: %.1f bytes/run%n", averageAllocated);
            }
        }
    }

    public static void printComparison(
            List<Benchmark.BenchmarkResult> bruteResults,
            List<Benchmark.BenchmarkResult> greedyResults) {
        double bruteAverage = Benchmark.calculateAverage(bruteResults);
        double greedyAverage = Benchmark.calculateAverage(greedyResults);
        double bruteAllocated = Benchmark.calculateAverageAllocatedBytes(bruteResults);
        double greedyAllocated = Benchmark.calculateAverageAllocatedBytes(greedyResults);

        System.out.println("\n=== Algorithm Comparison ===");
        System.out.printf("%-16s %-18s %-16s %-24s%n",
            "Algorithm", "Selected Events", "Average (ms)", "Allocated bytes/run");
        printComparisonRow("Brute Force", bruteResults, bruteAverage, bruteAllocated);
        printComparisonRow("Greedy", greedyResults, greedyAverage, greedyAllocated);

        System.out.println("\nAverage Runtime Chart (each # is relative runtime):");
        double longestTime = Math.max(bruteAverage, greedyAverage);
        if (longestTime < 0) {
            System.out.println("No completed trials to chart.");
            return;
        }

        printRuntimeBar("Brute Force", bruteAverage, longestTime);
        printRuntimeBar("Greedy", greedyAverage, longestTime);

        double largestAllocation = Math.max(bruteAllocated, greedyAllocated);
        System.out.println("\nAverage Allocation Chart (each # is relative allocated memory):");
        if (largestAllocation < 0) {
            System.out.println("Memory allocation measurement is unavailable on this JVM.");
        } else {
            printAllocationBar("Brute Force", bruteAllocated, largestAllocation);
            printAllocationBar("Greedy", greedyAllocated, largestAllocation);
        }
    }

    private static void printComparisonRow(
            String name,
            List<Benchmark.BenchmarkResult> results,
            double average,
            double averageAllocated) {
        String selectedCount = "N/A";
        for (Benchmark.BenchmarkResult result : results) {
            if (!result.isTimedOut()) {
                selectedCount = String.valueOf(result.getSelectedCount());
                break;
            }
        }

        String averageText = average < 0 ? "N/A" : String.format("%.3f", average);
        String allocationText = averageAllocated < 0
            ? "N/A" : String.format("%.1f", averageAllocated);
        System.out.printf("%-16s %-18s %-16s %-24s%n",
            name, selectedCount, averageText, allocationText);
    }

    private static void printRuntimeBar(String name, double average, double longestTime) {
        if (average < 0) {
            System.out.printf("%-12s | no completed trials%n", name);
            return;
        }

        int barLength = (int) Math.round(average / longestTime * 40);
        barLength = Math.max(1, barLength);
        System.out.printf("%-12s | %-40s %.3f ms%n",
                name, "#".repeat(barLength), average);
    }

    private static void printAllocationBar(
            String name,
            double averageAllocated,
            double largestAllocation) {
        if (averageAllocated < 0) {
            System.out.printf("%-12s | allocation unavailable%n", name);
            return;
        }

        int barLength = (int) Math.round(averageAllocated / largestAllocation * 40);
        barLength = Math.max(1, barLength);
        System.out.printf("%-12s | %-40s %.1f bytes/run%n",
                name, "#".repeat(barLength), averageAllocated);
    }
}