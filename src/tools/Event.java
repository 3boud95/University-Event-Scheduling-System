package tools;

public class Event {
    private final String id;
    private final int start;
    private final int finish;

    public Event(String id, int start, int finish) {
        this.id = id;
        this.start = start;
        this.finish = finish;
    }

    public String getId() {
        return id;
    }

    public int getStart() {
        return start;
    }

    public int getFinish() {
        return finish;
    }
}