import java.io.IOException;
import java.util.List;

import algorithms.BruteForce;
import algorithms.Greedy;
import io.InputHandler;
import io.InputGenerator;
import io.OutputHandler;
import tools.Benchmark;
import tools.Benchmark.BenchmarkResult;
import tools.Event;

public class App {
    private static final int TRIALS = 3;
    private static final int DEFAULT_GENERATED_EVENT_COUNT = 10;
    private static final String DEFAULT_INPUT_PATH = "sample.txt";

    public static void main(String[] args) {
        try {
            String inputPath = getInputPath(args);
            List<Event> events = InputHandler.readEvents(inputPath);

            System.out.println("Input loaded successfully!");
            System.out.println("Number of events: " + events.size());
            OutputHandler.printInput(events);

            List<Event> bruteSchedule = BruteForce.findBestSchedule(events);
            List<Event> greedySchedule = Greedy.solve(events);
            OutputHandler.printSchedule("Brute Force", bruteSchedule);
            OutputHandler.printSchedule("Greedy", greedySchedule);

            List<BenchmarkResult> bruteResults = Benchmark.runBenchmark(
                    "Brute Force", BruteForce::findBestSchedule, events, TRIALS);
            List<BenchmarkResult> greedyResults = Benchmark.runBenchmark(
                    "Greedy", Greedy::solve, events, TRIALS);

            OutputHandler.printBenchmark("Brute Force", bruteResults);
            OutputHandler.printBenchmark("Greedy", greedyResults);
            OutputHandler.printComparison(bruteResults, greedyResults);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static String getInputPath(String[] args) throws IOException {
        if (args.length == 0) {
            return DEFAULT_INPUT_PATH;
        }

        if ("--generate".equals(args[0])) {
            if (args.length > 2) {
                throw new IllegalArgumentException(
                        "Usage: App [input-file] or App --generate [event-count]");
            }

            int eventCount = args.length == 2
                    ? Integer.parseInt(args[1])
                    : DEFAULT_GENERATED_EVENT_COUNT;
            InputGenerator.generateRandomEvents(DEFAULT_INPUT_PATH, eventCount);
            System.out.println("Generated " + eventCount
                    + " random events in " + DEFAULT_INPUT_PATH + ".");
            return DEFAULT_INPUT_PATH;
        }

        if (args.length > 1) {
            throw new IllegalArgumentException(
                    "Usage: App [input-file] or App --generate [event-count]");
        }

        return args[0];
    }
}