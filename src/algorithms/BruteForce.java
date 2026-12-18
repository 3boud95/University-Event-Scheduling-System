package algorithms;

import java.util.ArrayList;
import java.util.List;
import tools.Event;

public class BruteForce {

    public static List<Event> findBestSchedule(List<Event> events) {

        List<Event> bestSchedule = new ArrayList<>();
        List<Event> currentSubset = new ArrayList<>();

        generateSubsets(0, events, currentSubset, bestSchedule);

        return bestSchedule;
    }

    private static void generateSubsets(
            int index,
            List<Event> events,
            List<Event> currentSubset,
            List<Event> bestSchedule) {

        if (index == events.size()) {

            if (isCompatible(currentSubset)
                    && currentSubset.size() > bestSchedule.size()) {

                bestSchedule.clear();
                bestSchedule.addAll(currentSubset);
            }

            return;
        }

        // Option 1: Exclude the current event
        generateSubsets(
                index + 1, events, currentSubset, bestSchedule);

        // Option 2: Include the current event
        currentSubset.add(events.get(index));

        generateSubsets(
                index + 1, events, currentSubset, bestSchedule);

        // Backtracking
        currentSubset.remove(currentSubset.size() - 1);
    }

    private static boolean isCompatible(List<Event> subset) {

        for (int i = 0; i < subset.size(); i++) {

            for (int j = i + 1; j < subset.size(); j++) {

                Event a = subset.get(i);
                Event b = subset.get(j);

                if (a.getFinish() > b.getStart()
                        && b.getFinish() > a.getStart()) {
                    return false;
                }
            }
        }

        return true;
    }
}
