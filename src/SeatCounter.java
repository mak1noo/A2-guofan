/** A single monitor protects all additions to one park's served-seat total. */
final class SeatCounter {
    private long seats;

    /** Adds admissions while holding the shared counter's own lock. */
    synchronized void add(int count) {
        seats += Check.minimum(count, 0, "Seat increment");
        ParkLog.write("Tally", "+" + count + " seats, total=" + seats);
    }

    /** Reads the total under the same lock as writers. */
    synchronized long get() { return seats; }
}
