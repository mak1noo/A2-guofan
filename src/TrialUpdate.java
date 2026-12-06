/** Keeps each worker's observed value between the read and write phases. */
final class TrialUpdate implements Runnable {
    private final CounterTrial trial;

    /** Shares the same two counters across both workers. */
    TrialUpdate(CounterTrial trial) {
        if (trial == null) { throw new IllegalArgumentException("Missing trial"); }
        this.trial = trial;
    }

    private int observed;
    private boolean readDone;

    /** Joining the read phase makes the stale values reproducible on every run. */
    public void run() {
        if (!readDone) {
            observed = trial.readUnsafe();
            readDone = true;
            ParkLog.write("Trial", Thread.currentThread().getName() + " read " + observed);
        } else {
            trial.commit(observed);
            ParkLog.write("Trial", Thread.currentThread().getName() + " wrote " + (observed + 1));
        }
    }
}
