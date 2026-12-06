/** Runs a fixed number of cycles on one attraction in a pool worker. */
final class CycleTask implements Runnable {
    private static final int TURNAROUND_MILLIS = 25;
    private final Attraction attraction;
    private final int cycles;

    /** Binds one registered attraction to a finite schedule. */
    CycleTask(Attraction attraction, int cycles) {
        if (attraction == null) { throw new IllegalArgumentException("Missing attraction"); }
        this.attraction = attraction;
        this.cycles = Check.minimum(cycles, 1, "Scheduled cycles");
    }

    /** Identifies the worker in the log so the concurrent schedules can be followed. */
    public void run() {
        String worker = Thread.currentThread().getName();
        ParkLog.write(worker, "Starting " + attraction.getName());
        try {
            for (int i = 0; i < cycles; i++) {
                attraction.runCycle();
                // Staff prepare the next batch between dispatches, outside the attraction lock.
                if (i + 1 < cycles) { Thread.sleep(TURNAROUND_MILLIS); }
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            ParkLog.write(worker, "Schedule interrupted for " + attraction.getName());
            return;
        }
        ParkLog.write(worker, "Finished " + attraction.getName());
    }
}
