package algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import tools.Event;

/*
 * ACTIVITY SELECTION - GREEDY (earliest finish time)
 *
 * PSEUDOCODE
 *   sort A by finish time
 *   S = empty, lastFinish = -infinity
 *   for each a in A:
 *       if a.start >= lastFinish: add a to S, lastFinish = a.finish
 *   return S
 *
 * OPTIMALITY PROOF
 * 1) Greedy choice: let g finish earliest, O be an optimal solution and f the
 *    first activity of O. finish(g) <= finish(f), so replacing f by g keeps O
 *    compatible and the same size. So some optimal solution contains g.
 * 2) Optimal substructure: after choosing g, the rest of an optimal solution
 *    must be optimal for the activities starting at or after finish(g).
 *    Otherwise a larger set plus g would beat the optimum.
 * 3) By induction on the number of activities, the greedy result is optimal.
 *
 * COMPLEXITY
 *   Sorting O(n log n) + one pass O(n) = O(n log n) time, O(n) space.
 */
public class Greedy {

    public static List<Event> solve(List<Event> events) {
        List<Event> sorted = new ArrayList<>(events);
        sorted.sort(Comparator.comparingInt(Event::getFinish));

        List<Event> selected = new ArrayList<>();
        int lastFinish = Integer.MIN_VALUE;
        for (Event event : sorted) {
            if (event.getStart() >= lastFinish) {
                selected.add(event);
                lastFinish = event.getFinish();
            }
        }
        return selected;
    }
}
