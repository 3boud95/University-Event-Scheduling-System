package io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import tools.Event;

public class InputHandler {

    public static List<Event> readEvents(String filePath) throws IOException {

        List<Event> events = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new FileReader(filePath))) {

            String firstLine = br.readLine();

            if (firstLine == null || firstLine.trim().isEmpty()) {
                throw new IllegalArgumentException("Input file is empty.");
            }

            int numberOfEvents;

            try {
                numberOfEvents = Integer.parseInt(firstLine.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("First line must contain the number of events.");
            }

            if (numberOfEvents < 0) {
                throw new IllegalArgumentException("Number of events cannot be negative.");
            }

            Set<String> usedIDs = new HashSet<>();

            for (int i = 0; i < numberOfEvents; i++) {

                String line = br.readLine();

                if (line == null || line.trim().isEmpty()) {
                    throw new IllegalArgumentException("Missing or empty event at line " + (i + 2));
                }

                String[] parts = line.trim().split("\\s+");

                if (parts.length != 3) {
                    throw new IllegalArgumentException("Invalid format at line " + (i + 2) + ". Expected: ID Start Finish");
                }

                String id = parts[0];

                if (!usedIDs.add(id)) {
                    throw new IllegalArgumentException("Duplicate event ID: " + id);
                }

                int start;
                int finish;

                try {
                    start = Integer.parseInt(parts[1]);
                    finish = Integer.parseInt(parts[2]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Start and finish must be integers at line " + (i + 2));
                }

                if (start >= finish) {
                    throw new IllegalArgumentException("Event " + id + " must have start time < finish time.");
                }

                events.add(new Event(id, start, finish));
            }

            String extraLine;

            while ((extraLine = br.readLine()) != null) {
                if (!extraLine.trim().isEmpty()) {
                    throw new IllegalArgumentException("Unexpected extra data after declared events.");
                }
            }
        }

        return events;
    }
}