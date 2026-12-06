import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Eight independent, repeatable demonstrations of one day at Harbour Park. */
public final class AssignmentTwo {
    private static final Staff OPERATOR = new Staff("001", "Ellis Morgan", 32);
    private static final Staff HOST = new Staff("002", "Casey Reed", 28, "Stage manager, theatre");
    private static final Visitor ADA = new Visitor("101", "Ada Marsh", 22, Visitor.SEASON);
    private static final Visitor SAM = new Visitor("102", "Sam Lee", 31);
    private static final Visitor JUNIOR = new Visitor("103", "Sam Lee", 12, Visitor.SEASON);
    private static final int RIDE_BATCH = 2;
    private static final int SHOW_BATCH = 3;
    private static final int SCHEDULED_CYCLES = 2;
    private static final int POOL_TIMEOUT_SECONDS = 30;

    private AssignmentTwo() { }

    /**
     * Runs the eight scenarios in assessment order.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        // Part 1: Identity and presentation order are independent decisions.
        heading(1, "People");
        people();
        // Part 2: The same employee can inspect unrelated objects.
        heading(2, "Attractions and inspections");
        inspections();
        // Part 3: Removing the head preserves everyone else's place.
        heading(3, "Waiting line");
        queue();
        // Part 4: Reports sort copies to preserve actual admission order.
        heading(4, "Visit history");
        history();
        // Part 5: Each subtype applies its own admission rule.
        heading(5, "Operating cycles");
        cycles();
        // Part 6: Seats count visits, while unique identities count people.
        heading(6, "Park registry");
        registry();
        // Part 7: Restore into a separate park before comparing domain state.
        heading(7, "Backup and restore");
        BackupDemo.demonstrate();
        // Part 8: Wait for all workers before reading the final tally.
        heading(8, "Concurrent operation");
        concurrent();
        ParkLog.write("Demo", "Eight parts finished.");
    }

    /** Gives each scenario a visible console boundary. */
    private static void heading(int part, String name) {
        System.out.println();
        ParkLog.write("Part " + part, name);
    }

    /** Makes a failed verification distinguishable from a successful run. */
    static void verify(String label, boolean success) {
        ParkLog.write("Check", (success ? "PASS " : "FAIL ") + label);
        if (!success) { throw new IllegalStateException(label); }
    }

    /** Creates a fresh ride so demonstrations cannot inherit earlier mutations. */
    static Ride ride() { return new Ride("010", "Harbour Wheel", RIDE_BATCH); }
    /** Creates a show with a different batch size. */
    static Show show() { return new Show("020", "Tide Theatre", SHOW_BATCH); }

    /** Exercises constructor defaults, explicit fields, validation and sorting. */
    private static void people() {
        List<Visitor> visitors = new ArrayList<>();
        visitors.add(SAM);
        visitors.add(ADA);
        visitors.add(JUNIOR);
        ParkLog.write("People", OPERATOR + " | " + HOST);
        ParkLog.write("People", "Before sorting " + visitors);
        Collections.sort(visitors);
        ParkLog.write("People", "By age " + visitors);
        verify("youngest first", visitors.get(0).equals(JUNIOR));
        Visitor copy = new Visitor(ADA.getId(), ADA.getName(), ADA.getAge(), ADA.getTicket());
        verify("matching visitor IDs have equal hashes", ADA.equals(copy)
                && ADA.hashCode() == copy.hashCode());
        Staff sameNumber = new Staff(ADA.getId(), ADA.getName(), ADA.getAge());
        verify("staff and visitor IDs are separate", !ADA.equals(sameNumber) && !sameNumber.equals(ADA));
        Visitor laterName = new Visitor("007", "Zoe Ward", ADA.getAge());
        Visitor laterId = new Visitor("999", ADA.getName(), ADA.getAge());
        verify("equal ages use name before ID", ADA.compareTo(laterName) < 0);
        verify("equal ages and names use ID", ADA.compareTo(laterId) < 0);
        try {
            new Visitor("A1", "Invalid ID", 9);
            verify("invalid ID rejected", false);
        } catch (IllegalArgumentException error) { ParkLog.write("Validation", error.getMessage()); }
        try {
            new Visitor("199", "Invalid age", -1);
            verify("negative age rejected", false);
        } catch (IllegalArgumentException error) { ParkLog.write("Validation", error.getMessage()); }
    }

    /** Shows allocation, removal, closure, outcomes and reopening. */
    private static void inspections() {
        Ride ride = ride();
        Show show = show();
        Toilet toilet = new Toilet("East facilities");
        ride.assignOperator(OPERATOR);
        ride.removeOperator();
        show.assignOperator(HOST);
        OPERATOR.performInspection(ride);
        OPERATOR.performInspection(toilet, Inspection.CLEANED);
        verify("both inspections completed", ride.isOpen() && toilet.isOpen()
                && Inspection.PASS.equals(ride.getOutcome()) && Inspection.CLEANED.equals(toilet.getOutcome()));
    }

    /** Places three named visitors in a known order. */
    static void fill(Attraction item) {
        item.joinLine(ADA);
        item.joinLine(JUNIOR);
        item.joinLine(SAM);
    }

    /** Exposes both ends of the FIFO example, including empty removal. */
    private static void queue() {
        Ride ride = ride();
        verify("empty removal", ride.takeNext() == null);
        fill(ride);
        ride.displayLine();
        verify("first arrival leaves first", ADA.equals(ride.takeNext()));
        ride.displayLine();
    }

    /** Uses same-name visitors with different tickets to expose the second key. */
    private static void history() {
        Show show = show();
        show.recordVisit(JUNIOR);
        show.recordVisit(SAM);
        show.recordVisit(ADA);
        show.displayHistory();
        verify("equal ID found", show.hasVisited(new Visitor("101", "Ada Marsh", 22, Visitor.SEASON)));
        verify("absent ID", !show.hasVisited(new Visitor("104", "Rory West", 17)));
        verify("three seats", show.servedSeats() == 3);
        show.displayByAge();
        show.displayByNameTicket();
        show.displayHistory();
    }

    /** Prints observable state before and after each tested cycle. */
    private static void cycle(Attraction item, boolean expected) {
        state(item);
        List<Visitor> remaining = item.waitingList();
        List<Visitor> admitted = item.visitHistory();
        int previousCycles = item.getCycles();
        int seats = expected ? Math.min(item.getBatchSize(), remaining.size()) : 0;
        for (int i = 0; i < seats; i++) { admitted.add(remaining.remove(0)); }
        verify(item.getName() + " cycle success=" + expected, item.runCycle() == expected);
        verify(item.getName() + " transferred " + seats + " seats in FIFO order",
                item.waitingList().equals(remaining) && item.visitHistory().equals(admitted));
        verify(item.getName() + " completed cycles", item.getCycles() == previousCycles + (expected ? 1 : 0));
        state(item);
    }

    /** Shows the FIFO line, chronological history and completed-cycle count together. */
    private static void state(Attraction item) {
        ParkLog.write(item.getName(), "Cycles=" + item.getCycles());
        item.displayLine();
        item.displayHistory();
    }

    /** Isolates each refusal reason and includes partial batches and an empty performance. */
    private static void cycles() {
        Ride ride = ride();
        fill(ride);
        cycle(ride, false);
        ride.assignOperator(OPERATOR);
        ride.beginInspection();
        cycle(ride, false);
        ride.finishInspection(Inspection.PASS);
        cycle(ride, true);
        cycle(ride, true);
        cycle(ride, false);
        Show show = show();
        cycle(show, false);
        show.assignOperator(HOST);
        fill(show);
        cycle(show, true);
        cycle(show, true);
        verify("ride and show each completed two cycles", ride.getCycles() == 2 && show.getCycles() == 2);
    }

    /** Builds independent fixtures with waiting and served visitors on both attractions. */
    static Park workingPark() {
        Park park = new Park();
        Ride ride = ride();
        Show show = show();
        park.register(ride);
        park.register(show);
        ride.assignOperator(OPERATOR);
        show.assignOperator(HOST);
        for (Attraction item : park.all()) {
            fill(item);
            item.runCycle();
            item.joinLine(ADA);
        }
        return park;
    }

    /** Counts repeat visits at one attraction and shared identities across attractions. */
    private static void registry() {
        Park park = workingPark();
        Attraction ride = park.find("010");
        ride.runCycle();
        verify("lookup miss", park.find("999") == null);
        verify("duplicate key refused", !park.register(ride()));
        verify("seven seats across three identities", park.report() == 3 && park.getTotal() == 7);
    }

    /** Runs real attraction jobs and then isolates a reproducible counter race. */
    private static void concurrent() {
        Park park = workingPark();
        long initial = park.getTotal();
        ExecutorService pool = Executors.newFixedThreadPool(park.all().size());
        for (Attraction item : park.all()) {
            pool.execute(new CycleTask(item, SCHEDULED_CYCLES));
        }
        pool.shutdown();
        try {
            if (!pool.awaitTermination(POOL_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                pool.shutdownNow();
                ParkLog.write("Pool", "Timed out. Cancellation requested. Final total unavailable.");
                return;
            }
            long historyTotal = 0;
            for (Attraction item : park.all()) { historyTotal += item.servedSeats(); }
            ParkLog.write("Pool", "All finished. Initial=" + initial + ", final=" + park.getTotal());
            verify("eight seats match histories", park.getTotal() == 8 && park.getTotal() == historyTotal);
            verify("controlled lost update", CounterTrial.demonstrate());
        } catch (InterruptedException error) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            ParkLog.write("Pool", "Wait interrupted. Final results unavailable.");
        }
    }
}
