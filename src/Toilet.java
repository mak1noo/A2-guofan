/** A park facility that shares the inspection contract with a ride. */
public final class Toilet implements Inspectable {
    private final Inspection inspection;

    /**
     * Names the facility in inspection logs.
     *
     * @param name display name
     */
    public Toilet(String name) {
        inspection = new Inspection(Check.text(name, "Facility"), true, Inspection.NONE);
    }

    /** {@inheritDoc} */
    public String getName() { return inspection.getName(); }

    /** {@inheritDoc} */
    public boolean beginInspection() { return inspection.beginInspection(); }
    /** {@inheritDoc} */
    public void finishInspection(String outcome) { inspection.finishInspection(outcome); }
    /** {@inheritDoc} */
    public boolean isOpen() { return inspection.isOpen(); }
    /** {@inheritDoc} */
    public String getOutcome() { return inspection.getOutcome(); }
}
