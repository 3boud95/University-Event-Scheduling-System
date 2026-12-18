# University Event Scheduling System

This Java program selects a maximum-size set of non-overlapping events. It prints the input schedule and timeline, the schedules selected by both algorithms, and benchmark timings.

## Requirements

- Java Development Kit (JDK) 11 or later
- Run commands from the project root directory

## Run

In VS Code, open the project and run the `App` class. To compile and run from a terminal:

```powershell
javac -d bin src\App.java src\algorithms\BruteForce.java src\algorithms\Greedy.java src\io\InputHandler.java src\io\InputGenerator.java src\io\OutputHandler.java src\tools\Benchmark.java src\tools\Event.java
java -cp bin App
```

By default, the program reads `sample.txt` from the project root. Pass another input file as the first argument:

```powershell
java -cp bin App "path\to\events.txt"
```

To explicitly generate random events and then run the program on them, use the default 10 events or provide a count. For example, the second command generates 15 events:

```powershell
java -cp bin App --generate       # Generate 10 random events
java -cp bin App --generate 15    # Generate 15 random events
```

The event count defaults to 10 and must be between 0 and 20. Generation overwrites `sample.txt`, then runs the program using that generated file. It never happens automatically. Keep generated inputs small because Brute Force checks all possible event subsets.

## Input Format

The first line is the number of events. Each following line contains a unique event ID, start time, and finish time, separated by spaces or tabs. Times must be integers, and each event's start time must be earlier than its finish time.

```text
4
Registration 8 9
Opening 9 10
CodingLab 10 12
DroneDemo 11 13
```

Event IDs cannot contain whitespace. The file must contain exactly the declared number of event rows; blank lines after the events are allowed.

## Algorithms

- **Brute Force** checks possible event subsets and returns a largest compatible schedule. Its running time grows exponentially, so it is best for smaller inputs.
- **Greedy** sorts events by finish time and selects each event that starts after or when the previous selected event finishes. For this unweighted scheduling problem, it finds an optimal-size schedule in $O(n \log n)$ time.

Events that touch at an endpoint are compatible. For example, an event ending at time 10 can be followed by one starting at time 10.

### Complexity Comparison

Here, $n$ is the number of input events. Space complexity is auxiliary space and includes the schedules and recursive state, but excludes the input list.

| Algorithm | Time Complexity | Space Complexity | Notes |
|---|---:|---:|---|
| Brute Force | $O(n^2 2^n)$ | $O(n)$ | Checks all $2^n$ subsets; each subset may need a pairwise compatibility check. |
| Greedy | $O(n \log n)$ | $O(n)$ | Sorts a copy of the events, then scans it once. |

### Pseudocode

**Brute Force**

```text
best = empty schedule

search(index, current):
	if index == number of events:
		if current is compatible and larger than best:
			best = copy of current
		return

	search(index + 1, current)          // skip this event
	add event[index] to current
	search(index + 1, current)          // take this event
	remove last event from current       // backtrack
```

**Greedy**

```text
sort events by finish time
selected = empty schedule
lastFinish = smallest possible time

for each event:
	if event.start >= lastFinish:
		add event to selected
		lastFinish = event.finish

return selected
```

### Example Execution Traces

The traces below use the events in `sample.txt`.

**Greedy trace:** events are considered in increasing finish-time order.

| Event | Interval | Decision | Reason |
|---|---:|---|---|
| Registration | 8-9 | Select | First event |
| Opening | 9-10 | Select | Starts at the previous finish |
| CodingLab | 10-12 | Select | Starts at the previous finish |
| DroneDemo | 11-13 | Skip | Starts before time 12 |
| Lunch | 12-13 | Select | Starts at the previous finish |
| CareerTalk | 13-14 | Select | Starts at the previous finish |
| ProjectShowcase | 13-15 | Skip | Starts before time 14 |
| PanelDiscussion | 14-16 | Select | Starts at the previous finish |
| Closing | 16-17 | Select | Starts at the previous finish |

The selected schedule contains 7 events.

**Brute Force trace:** the search makes include/skip decisions for each event and eventually evaluates every one of the $2^9 = 512$ possible subsets. One candidate path is:

| Event | Decision |
|---|---|
| Registration | Include |
| Opening | Include |
| CodingLab | Include |
| DroneDemo | Skip |
| Lunch | Include |
| CareerTalk | Include |
| ProjectShowcase | Skip |
| PanelDiscussion | Include |
| Closing | Include |

At this leaf, the candidate is compatible and contains 7 events. The algorithm keeps it if it is larger than the best schedule found so far. The complete search evaluates the other subsets too, ensuring that no larger compatible schedule exists.

## Benchmark Output

Each algorithm runs once as a warm-up, then runs three measured trials. The warm-up is excluded from the displayed results and average. Each run has a five-minute timeout. The output shows each trial's selected-event count and runtime, followed by the average of completed trials.

After the individual trial tables, the program prints a side-by-side comparison of selected-event counts and average runtimes, followed by a horizontal runtime chart. The chart bars are scaled relative to the slower completed average; they compare these measurements for the current input and are not a complexity plot.

## Project Structure

```text
src/
	App.java
	algorithms/
		BruteForce.java
		Greedy.java
	io/
		InputHandler.java
		InputGenerator.java
		OutputHandler.java
	tools/
		Benchmark.java
		Event.java
sample.txt
```
