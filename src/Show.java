/** A staffed show performs even to an empty house. */
public final class Show extends Attraction {
    /**
     * Creates a show before its first performance.
     *
     * @param id numeric identifier, with leading zeroes preserved
     * @param name display name
     * @param batch maximum admissions per cycle
     */
    public Show(String id, String name, int batch) { this(id, name, batch, 0); }

    /** Restores the number of performances, including empty performances. */
    Show(String id, String name, int batch, int cycles) { super(id, name, batch, cycles); }

    /** An assigned operator is sufficient for a performance. */
    protected String refusal(boolean empty) { return null; }
}
