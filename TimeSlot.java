/**
 * A half-open time interval [start, end).
 * Two slots are "equal" (compareTo == 0) when they overlap.
 */
public class TimeSlot implements ITimeSlot {

    private IDateTime start;
    private IDateTime end;

    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null || start.compareTo(end) >= 0) {
            throw new IllegalArgumentException("Start must be before end");
        }
        this.start = start;
        this.end = end;
    }

    public IDateTime getStart() {
        return start;
    }

    public IDateTime getEnd() {
        return end;
    }

    // O(1)
    public int compareTo(ITimeSlot other) {
        if (end.compareTo(other.getStart()) <= 0) {
            return -1; // this ends before (or exactly when) other starts
        }
        if (start.compareTo(other.getEnd()) >= 0) {
            return 1;  // this starts after (or exactly when) other ends
        }
        return 0;      // overlap
    }

    public String toString() {
        return start.format() + " - " + end.format();
    }
}
