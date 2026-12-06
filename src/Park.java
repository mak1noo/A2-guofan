import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/** Registry, admission tally and visitor reports for one day's park operation. */
public final class Park {
    private final HashMap<String, Attraction> attractions = new HashMap<>();
    private final SeatCounter counter = new SeatCounter();

    /**
     * Rejects duplicate keys and sharing a live attraction between parks.
     *
     * @param item attraction to register
     * @return true if the attraction joined this park
     */
    public synchronized boolean register(Attraction item) {
        if (item == null || attractions.containsKey(item.getId()) || !item.attach(counter)) {
            ParkLog.write("Park", "Registration refused: missing, duplicate or already registered attraction.");
            return false;
        }
        attractions.put(item.getId(), item);
        ParkLog.write("Park", "Registered " + item.getId() + " " + item.getName());
        return true;
    }

    /**
     * Retrieves the attraction directly by key.
     *
     * @param id numeric identifier, with leading zeroes preserved
     * @return the matching attraction or null
     */
    public synchronized Attraction find(String id) {
        Attraction item = attractions.get(id);
        ParkLog.write("Park", "Lookup " + id + ": " + (item == null ? "missing" : item.getName()));
        return item;
    }

    /**
     * Returns a stable report order without depending on hash iteration order.
     *
     * @return a detached list ordered by identifier
     */
    public synchronized List<Attraction> all() {
        List<String> keys = new ArrayList<>(attractions.keySet());
        Collections.sort(keys);
        List<Attraction> result = new ArrayList<>();
        for (String key : keys) { result.add(attractions.get(key)); }
        return result;
    }

    /**
     * Reports every attraction's seats and counts each served identity once.
     *
     * @return the number of distinct served people
     */
    public int report() {
        HashSet<Visitor> distinct = new HashSet<>();
        long reportedSeats = 0;
        for (Attraction item : all()) {
            // Derive each row and both totals from the same admissions.
            List<Visitor> visits = item.visitHistory();
            ParkLog.write(item.getName(), "Served seats=" + visits.size());
            reportedSeats += visits.size();
            distinct.addAll(visits);
        }
        ParkLog.write("Park", "Distinct visitors=" + distinct.size() + ", total seats=" + reportedSeats);
        return distinct.size();
    }

    /**
     * Returns the live shared seat count.
     *
     * @return the live number of admissions
     */
    public long getTotal() { return counter.get(); }
}
