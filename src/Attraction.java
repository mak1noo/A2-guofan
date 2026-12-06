import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/** Shared lifecycle of an attraction, including ordered waiting and service records. */
public abstract class Attraction {
    private final String id;
    private final String name;
    private final int batchSize;
    private final Queue<Visitor> waiting = new LinkedList<>();
    private final List<Visitor> history = new ArrayList<>();
    private int cycles;
    private Staff operator;
    private SeatCounter counter;

    /**
     * Establishes the configuration and the initial or restored cycle count.
     *
     * @param id numeric identifier, with leading zeroes preserved
     * @param name display name
     * @param batchSize maximum admissions per cycle
     * @param cycles previously completed cycles
     */
    protected Attraction(String id, String name, int batchSize, int cycles) {
        this.id = Check.id(id);
        this.name = Check.text(name, "Attraction name");
        this.batchSize = Check.minimum(batchSize, 1, "Batch size");
        this.cycles = Check.minimum(cycles, 0, "Cycles");
    }

    /**
     * Returns the key used by the park registry.
     *
     * @return the stable identifier
     */
    public final String getId() { return id; }
    /**
     * Returns the display name.
     *
     * @return the display name
     */
    public final String getName() { return name; }
    /**
     * Returns the maximum admissions per cycle.
     *
     * @return the positive seating capacity
     */
    public final int getBatchSize() { return batchSize; }
    /**
     * Returns the number of completed cycles.
     *
     * @return the completed-cycle count
     */
    public final synchronized int getCycles() { return cycles; }
    /**
     * Returns the assigned employee, or null for an unstaffed attraction.
     *
     * @return the assigned employee, or null
     */
    public final synchronized Staff getOperator() { return operator; }

    /**
     * Assigns a valid operator.
     *
     * @param staff employee to assign
     */
    public final synchronized void assignOperator(Staff staff) {
        if (staff == null) {
            ParkLog.write(name, "Assignment refused: missing staff.");
            return;
        }
        operator = staff;
        ParkLog.write(name, "Operator assigned: " + staff);
    }

    /** Leaves the attraction unstaffed. */
    public final synchronized void removeOperator() {
        ParkLog.write(name, "Removing operator: " + operator);
        operator = null;
    }

    /**
     * Appends a visitor to the tail.
     *
     * @param visitor visitor whose identity or admission is being processed
     */
    public final synchronized void joinLine(Visitor visitor) {
        if (visitor == null) {
            ParkLog.write(name, "Queue entry refused: missing visitor.");
            return;
        }
        waiting.offer(visitor);
        ParkLog.write(name, "Joined line: " + visitor);
    }

    /**
     * Removes and logs the head, returning null for an empty line.
     *
     * @return the former head, or null if the line was empty
     */
    public final synchronized Visitor takeNext() {
        Visitor visitor = waiting.poll();
        ParkLog.write(name, visitor == null ? "Line is empty." : "Left head of line: " + visitor);
        return visitor;
    }

    /**
     * Returns a detached FIFO snapshot.
     *
     * @return a new list in arrival order
     */
    public final synchronized List<Visitor> waitingList() { return new ArrayList<>(waiting); }
    /**
     * Returns a detached chronological snapshot, including repeat visits.
     *
     * @return a new list in chronological service order
     */
    public final synchronized List<Visitor> visitHistory() { return new ArrayList<>(history); }

    /**
     * Records one seat, including repeated visits by the same individual.
     *
     * @param visitor visitor whose identity or admission is being processed
     */
    public final synchronized void recordVisit(Visitor visitor) {
        if (visitor == null) {
            ParkLog.write(name, "History entry refused: missing visitor.");
            return;
        }
        history.add(visitor);
        ParkLog.write(name, "Seat recorded: " + visitor);
        if (counter != null) {
            counter.add(1);
        }
    }

    /**
     * Reports identity-based membership.
     *
     * @param visitor visitor whose identity or admission is being processed
     * @return true if the history contains this ID
     */
    public final synchronized boolean hasVisited(Visitor visitor) {
        boolean found = history.contains(visitor);
        ParkLog.write(name, "History contains " + visitor + " = " + found);
        return found;
    }

    /**
     * Reports the chronological history size, including repeats.
     *
     * @return the number of recorded admissions
     */
    public final synchronized int servedSeats() {
        ParkLog.write(name, "Served seats=" + history.size());
        return history.size();
    }

    /** Prints every waiting visitor in FIFO order. */
    public final void displayLine() { ParkLog.write(name, "Waiting (FIFO) " + waitingList()); }
    /** Prints the chronological service record. */
    public final void displayHistory() { ParkLog.write(name, "History (service order) " + visitHistory()); }
    /** Prints a naturally ordered copy without rearranging the service record. */
    public final void displayByAge() {
        List<Visitor> copy = visitHistory();
        Collections.sort(copy);
        ParkLog.write(name, "History (age, name, ID) " + copy);
    }

    /** Prints the independent name and ticket ordering. */
    public final void displayByNameTicket() {
        List<Visitor> copy = visitHistory();
        Collections.sort(copy, new NameTicketOrder());
        ParkLog.write(name, "History (name, ticket) " + copy);
    }

    /** Associates the attraction with exactly one park and counts existing seats once. */
    final synchronized boolean attach(SeatCounter parkCounter) {
        if (parkCounter == null || counter != null) {
            return false;
        }
        counter = parkCounter;
        counter.add(history.size());
        return true;
    }

    /**
     * Supplies the subtype's refusal reason, or null when it can operate.
     *
     * @param empty whether the waiting line is empty
     * @return the refusal reason, or null to admit a batch
     */
    protected abstract String refusal(boolean empty);

    /**
     * Runs one indivisible cycle for this attraction and reports its success.
     *
     * @return true if a cycle completed
     */
    public final synchronized boolean runCycle() {
        String reason = operator == null ? "no operator" : refusal(waiting.isEmpty());
        if (reason == null && cycles == Integer.MAX_VALUE) {
            reason = "cycle counter at its limit";
        }
        if (reason != null) {
            ParkLog.write(name, "Cycle refused: " + reason);
            return false;
        }
        int seats = Math.min(batchSize, waiting.size());
        for (int i = 0; i < seats; i++) {
            recordVisit(takeNext());
        }
        cycles++;
        ParkLog.write(name, "Completed cycle " + cycles + ", seats=" + seats);
        return true;
    }
}
