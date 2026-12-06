/** Repeats a legal lost-update interleaving using two read and two write tasks. */
final class CounterTrial {
    private int unsafe;
    private final SeatCounter safe = new SeatCounter();

    /** Reads one plain integer for the deliberately split update. */
    int readUnsafe() { return unsafe; }

    /** Publishes the stale calculation and performs one protected addition. */
    void commit(int observed) {
        unsafe = observed + 1;
        safe.add(1);
    }

    /** Starts both tasks before joining either one. */
    private void phase(TrialUpdate first, TrialUpdate second) throws InterruptedException {
        Thread left = new Thread(first, "Left");
        Thread right = new Thread(second, "Right");
        left.start();
        right.start();
        left.join();
        right.join();
    }

    /** Compares split updates with two whole synchronized additions. */
    static boolean demonstrate() throws InterruptedException {
        CounterTrial trial = new CounterTrial();
        TrialUpdate first = new TrialUpdate(trial);
        TrialUpdate second = new TrialUpdate(trial);
        trial.phase(first, second);
        trial.phase(first, second);
        ParkLog.write("Trial", "Expected=2, unsafe=" + trial.unsafe + ", synchronized=" + trial.safe.get());
        return trial.unsafe == 1 && trial.safe.get() == 2;
    }
}
