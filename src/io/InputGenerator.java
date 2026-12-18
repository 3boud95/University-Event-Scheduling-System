package io;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class InputGenerator {
    private static final int MAX_EVENTS = 20;

    private InputGenerator() {
    }

    public static void generateRandomEvents(String filePath, int eventCount)
            throws IOException {
        if (eventCount < 0 || eventCount > MAX_EVENTS) {
            throw new IllegalArgumentException(
                    "Generated event count must be between 0 and " + MAX_EVENTS + ".");
        }

        Random random = new Random();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(String.valueOf(eventCount));
            writer.newLine();

            for (int i = 1; i <= eventCount; i++) {
                int start = random.nextInt(48);
                int finish = start + 1 + random.nextInt(8);

                writer.write("Event" + i + " " + start + " " + finish);
                writer.newLine();
            }
        }
    }
}