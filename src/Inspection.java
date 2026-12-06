/** Owns the inspection lifecycle for a single facility or ride. */
final class Inspection implements Inspectable {
    static final String NONE = "UNCHECKED";
    static final String PASS = "PASS";
    static final String CLEANED = "CLEANED";
    private final String label;
    private boolean open;
    private String outcome;

    /** Accepts a validated inspection snapshot, including an unfinished check. */
    Inspection(String label, boolean open, String outcome) {
        this.label = Check.text(label, "Inspection label");
        if (!NONE.equals(outcome)) {
            validateResult(outcome);
        }
        this.open = open;
        this.outcome = outcome;
    }

    /** Only completed checks may supply an outcome. */
    static void validateResult(String result) {
        if (!PASS.equals(result) && !CLEANED.equals(result)) {
            throw new IllegalArgumentException("Unknown inspection result: " + result);
        }
    }

    /** {@inheritDoc} */
    public String getName() { return label; }

    /** Prevents two simultaneous inspections of the same item. */
    public synchronized boolean beginInspection() {
        if (!open) {
            ParkLog.write(label, "Inspection refused: already closed.");
            return false;
        }
        open = false;
        ParkLog.write(label, "Inspection started. CLOSED to use.");
        return true;
    }

    /** Checks the outcome before changing the recorded state. */
    public synchronized void finishInspection(String result) {
        if (open) {
            ParkLog.write(label, "Finish refused: no inspection in progress.");
            return;
        }
        validateResult(result);
        outcome = result;
        open = true;
        ParkLog.write(label, "Inspection recorded: " + outcome + ". OPEN to use.");
    }

    /** Returns the current availability. */
    public synchronized boolean isOpen() { return open; }

    /** Returns the most recent completed outcome. */
    public synchronized String getOutcome() { return outcome; }
}
