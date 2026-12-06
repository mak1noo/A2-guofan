/** A ticket holder whose natural presentation order is age, name, then ID. */
public final class Visitor extends Person implements Comparable<Visitor> {
    /** Single-day admission. */
    public static final String DAY = "DAY";
    /** Season admission. */
    public static final String SEASON = "SEASON";
    private final String ticket;

    /**
     * Issues the default day ticket.
     *
     * @param id numeric identifier, with leading zeroes preserved
     * @param name display name
     * @param age age in completed years
     */
    public Visitor(String id, String name, int age) { this(id, name, age, DAY); }

    /**
     * Issues a ticket from the supported ticket categories.
     *
     * @param id numeric identifier, with leading zeroes preserved
     * @param name display name
     * @param age age in completed years
     * @param ticket DAY or SEASON ticket value
     */
    public Visitor(String id, String name, int age, String ticket) {
        super(id, name, age);
        if (!DAY.equals(ticket) && !SEASON.equals(ticket)) {
            throw new IllegalArgumentException("Unknown ticket: " + ticket);
        }
        this.ticket = ticket;
    }

    /**
     * Returns the ticket category.
     *
     * @return the validated ticket category
     */
    public String getTicket() { return ticket; }

    /** Orders same-age visitors by name, then by their original digit strings. */
    @Override
    public int compareTo(Visitor other) {
        if (getAge() < other.getAge()) { return -1; }
        if (getAge() > other.getAge()) { return 1; }
        int byName = getName().compareTo(other.getName());
        return byName == 0 ? getId().compareTo(other.getId()) : byName;
    }

    /** Includes the role-specific ticket as well as every inherited field. */
    @Override
    public String toString() { return "Visitor(" + super.toString() + ", ticket=" + ticket + ")"; }
}
