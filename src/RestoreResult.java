import java.util.ArrayList;
import java.util.List;

/** Carries the usable park and skipped-row count, or a null park on file failure. */
public final class RestoreResult {
    private final Park park;
    private final List<String> skippedRows;

    /** Records the outcome of a file read, including any skipped rows. */
    RestoreResult(Park park, List<String> skippedRows) {
        this.park = park;
        this.skippedRows = new ArrayList<>(skippedRows);
    }

    /**
     * Returns a new park if the file was read to its end.
     *
     * @return the restored park, or null after a file-level failure
     */
    public Park getPark() { return park; }
    /**
     * Returns the number of malformed records found.
     *
     * @return the number of rejected records
     */
    public int getSkipped() { return skippedRows.size(); }

    /**
     * Returns the diagnostics in physical file order.
     *
     * @return a detached list of rejected line numbers and reasons
     */
    public List<String> getSkippedRows() { return new ArrayList<>(skippedRows); }
}
