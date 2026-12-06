/** Shared inspection operations for facilities and attractions that require checks. */
public interface Inspectable {
    /**
     * Identifies the inspected item in the employee's report.
     *
     * @return the display name of the facility or attraction
     */
    String getName();

    /**
     * Closes an available object and reports whether the inspection began.
     *
     * @return true if this call closed the item
     */
    boolean beginInspection();

    /**
     * Records a completed check and reopens the object.
     *
     * @param outcome validated result of the completed inspection
     */
    void finishInspection(String outcome);

    /**
     * Reports closure while a check is in progress.
     *
     * @return true if the item is available
     */
    boolean isOpen();

    /**
     * Reports the outcome of the last completed inspection.
     *
     * @return the last result or UNCHECKED
     */
    String getOutcome();
}
