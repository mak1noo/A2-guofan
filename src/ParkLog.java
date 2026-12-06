/** Prints labelled events from all eight scenarios. */
final class ParkLog {
    private ParkLog() { }

    /** Identifies the source of each event on a single console line. */
    static void write(String source, String message) {
        System.out.println("[" + source + "] " + message);
    }
}
