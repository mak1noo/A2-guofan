import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Persists a park in dependency order with one tab-delimited record per line. */
public final class ParkBackup {
    private static final String SEP = "\t";
    private static final String RIDE = "RIDE";
    private static final String SHOW = "SHOW";
    private static final String OPERATOR = "OPERATOR";
    private static final String WAIT = "WAIT";
    private static final String HISTORY = "HISTORY";

    private ParkBackup() { }

    /** Encodes a person's fields inline so each visit can be recovered independently. */
    private static String personRow(String tag, String owner, Person person, String role) {
        return tag + SEP + owner + SEP + person.getId() + SEP + person.getName()
                + SEP + person.getAge() + SEP + role;
    }

    /** Captures one attraction consistently, with its header ahead of its children. */
    private static List<String> rows(Attraction item) {
        List<String> rows = new ArrayList<>();
        synchronized (item) {
            String id = item.getId();
            String fields = id + SEP + item.getName() + SEP + item.getBatchSize() + SEP + item.getCycles();
            if (item instanceof Ride) {
                Ride ride = (Ride) item;
                rows.add(RIDE + SEP + fields + SEP + ride.isOpen() + SEP + ride.getOutcome());
            } else if (item instanceof Show) {
                rows.add(SHOW + SEP + fields);
            } else {
                throw new IllegalArgumentException("Unsupported attraction: " + item.getName());
            }
            Staff staff = item.getOperator();
            if (staff != null) { rows.add(personRow(OPERATOR, id, staff, staff.getPosition())); }
            for (Visitor visitor : item.waitingList()) {
                rows.add(personRow(WAIT, id, visitor, visitor.getTicket()));
            }
            for (Visitor visitor : item.visitHistory()) {
                rows.add(personRow(HISTORY, id, visitor, visitor.getTicket()));
            }
        }
        return rows;
    }

    /**
     * Writes a snapshot directly to the destination and reports write or close failures.
     *
     * @param park park to save
     * @param target destination backup file
     * @return true if every record was written and the writer closed successfully
     */
    public static boolean save(Park park, File target) {
        if (park == null || target == null) {
            ParkLog.write("Backup", "Save refused: missing park or target.");
            return false;
        }
        int count = 0;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(target))) {
            for (Attraction item : park.all()) {
                for (String row : rows(item)) {
                    writer.write(row);
                    writer.newLine();
                    count++;
                }
            }
        } catch (IOException | IllegalArgumentException error) {
            ParkLog.write("Backup", "Save failed for " + target + ": " + error.getMessage()
                    + ". The destination may be incomplete.");
            return false;
        }
        // Closing a buffered writer can fail, so report success only after it closes.
        ParkLog.write("Backup", "Saved " + count + " records to " + target);
        return true;
    }

    /** Validates the exact width before indexing a record. */
    private static void width(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException(fields[0] + " expects " + expected + " fields");
        }
    }

    /** Reconstructs only fully validated records, preserving the order of visit rows. */
    private static void restoreRow(Park park, String line) {
        String[] f = line.split(SEP, -1);
        String tag = f[0];
        if (RIDE.equals(tag) || SHOW.equals(tag)) {
            boolean ride = RIDE.equals(tag);
            width(f, ride ? 7 : 5);
            int batch = Integer.parseInt(f[3]);
            int cycles = Integer.parseInt(f[4]);
            Attraction item;
            if (ride) {
                if (!"true".equals(f[5]) && !"false".equals(f[5])) {
                    throw new IllegalArgumentException("Invalid ride availability: " + f[5]);
                }
                item = new Ride(f[1], f[2], batch, cycles, "true".equals(f[5]), f[6]);
            } else {
                item = new Show(f[1], f[2], batch, cycles);
            }
            if (!park.register(item)) { throw new IllegalArgumentException("Duplicate ID " + f[1]); }
            return;
        }
        if (!OPERATOR.equals(tag) && !WAIT.equals(tag) && !HISTORY.equals(tag)) {
            throw new IllegalArgumentException("Unknown record tag '" + tag + "'");
        }
        width(f, 6);
        Attraction owner = park.find(f[1]);
        if (owner == null) { throw new IllegalArgumentException("Unknown attraction " + f[1]); }
        int age = Integer.parseInt(f[4]);
        if (OPERATOR.equals(tag)) {
            if (owner.getOperator() != null) { throw new IllegalArgumentException("Duplicate operator"); }
            owner.assignOperator(new Staff(f[2], f[3], age, f[5]));
        } else {
            Visitor visitor = new Visitor(f[2], f[3], age, f[5]);
            if (WAIT.equals(tag)) { owner.joinLine(visitor); }
            else { owner.recordVisit(visitor); }
        }
    }

    /**
     * Skips individual bad records and discards an incomplete read on file-level failure.
     *
     * @param source backup file to read
     * @return the recovery result with the skipped-row count
     */
    public static RestoreResult load(File source) {
        List<String> skippedRows = new ArrayList<>();
        if (source == null || !source.exists() || !source.isFile()) {
            String reason = source != null && source.exists() ? "not a regular file" : "missing file";
            ParkLog.write("Restore", "Cannot open " + source + ": " + reason);
            return new RestoreResult(null, skippedRows);
        }
        Park park = new Park();
        int number = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(source))) {
            String line;
            while ((line = reader.readLine()) != null) {
                number++;
                try {
                    restoreRow(park, line);
                } catch (IllegalArgumentException error) {
                    String problem = "Skipped line " + number + ": " + error.getMessage();
                    skippedRows.add(problem);
                    ParkLog.write("Restore", problem);
                }
            }
        } catch (IOException error) {
            ParkLog.write("Restore", "Read failed for " + source + ": " + error.getMessage());
            return new RestoreResult(null, skippedRows);
        }
        int skipped = skippedRows.size();
        ParkLog.write("Restore", (skipped == 0 ? "Complete" : "Partial") + " restore: accepted="
                + (number - skipped) + ", skipped=" + skipped + ", file=" + source);
        return new RestoreResult(park, skippedRows);
    }
}
