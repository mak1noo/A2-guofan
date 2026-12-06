/** An employee who can operate an attraction and inspect any inspectable item. */
public final class Staff extends Person {
    private final String position;

    /**
     * Assigns a general operator position.
     *
     * @param id numeric identifier, with leading zeroes preserved
     * @param name display name
     * @param age age in completed years
     */
    public Staff(String id, String name, int age) { this(id, name, age, "Operator"); }

    /**
     * Records the employee's position.
     *
     * @param id numeric identifier, with leading zeroes preserved
     * @param name display name
     * @param age age in completed years
     * @param position employee position
     */
    public Staff(String id, String name, int age, String position) {
        super(id, name, age);
        this.position = Check.text(position, "Position");
    }

    /**
     * Returns the employee's position.
     *
     * @return the position held by this employee
     */
    public String getPosition() { return position; }

    /**
     * Performs a routine inspection with a pass result.
     *
     * @param item item to inspect
     */
    public void performInspection(Inspectable item) { performInspection(item, Inspection.PASS); }

    /**
     * Calls the same contract for every kind of inspectable item.
     *
     * @param item item to inspect
     * @param result outcome to record
     */
    public void performInspection(Inspectable item, String result) {
        if (item == null) {
            ParkLog.write(getName(), "Inspection refused: no item.");
            return;
        }
        Inspection.validateResult(result);
        if (item.beginInspection()) {
            ParkLog.write(getName(), item.getName() + " open during check: " + item.isOpen());
            item.finishInspection(result);
            ParkLog.write(getName(), item.getName() + " open after check: " + item.isOpen() + ", outcome=" + item.getOutcome());
        }
    }

    /** Includes every employee field. */
    @Override
    public String toString() { return "Staff(" + super.toString() + ", position=" + position + ")"; }
}
