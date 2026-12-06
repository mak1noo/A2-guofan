import java.util.Comparator;

/** Orders visitors by name and then ticket, independently of age. */
public final class NameTicketOrder implements Comparator<Visitor> {
    /** Equal name and ticket retain service order under the stable list sort. */
    @Override
    public int compare(Visitor left, Visitor right) {
        int byName = left.getName().compareTo(right.getName());
        return byName == 0 ? left.getTicket().compareTo(right.getTicket()) : byName;
    }
}
