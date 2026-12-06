/** A ride requires an open inspection status and at least one waiting visitor. */
public final class Ride extends Attraction implements Inspectable {
    private final Inspection inspection;

    /**
     * Opens a new ride before its first inspection.
     *
     * @param id numeric identifier, with leading zeroes preserved
     * @param name display name
     * @param batch maximum admissions per cycle
     */
    public Ride(String id, String name, int batch) {
        this(id, name, batch, 0, true, Inspection.NONE);
    }

    /** Rebuilds all ride-specific fields before registration. */
    Ride(String id, String name, int batch, int cycles, boolean open, String outcome) {
        super(id, name, batch, cycles);
        inspection = new Inspection(name, open, outcome);
    }

    /** {@inheritDoc} */
    protected String refusal(boolean empty) {
        if (!isOpen()) { return "closed for inspection"; }
        return empty ? "empty queue" : null;
    }

    /** Uses the ride monitor so that closure and cycle admission cannot overlap. */
    public synchronized boolean beginInspection() { return inspection.beginInspection(); }
    /** {@inheritDoc} */
    public synchronized void finishInspection(String result) { inspection.finishInspection(result); }
    /** {@inheritDoc} */
    public synchronized boolean isOpen() { return inspection.isOpen(); }
    /** {@inheritDoc} */
    public synchronized String getOutcome() { return inspection.getOutcome(); }
}
