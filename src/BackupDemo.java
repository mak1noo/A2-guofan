import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/** Builds readable backup fixtures and verifies the restored objects through their domain API. */
final class BackupDemo {
    private BackupDemo() { }

    /** Allocates a fresh run directory so previous backups remain available for inspection. */
    private static File directory() throws IOException {
        int number = 1;
        while (true) {
            File folder = new File("park-demo-" + number);
            if (folder.mkdir()) {
                ParkLog.write("Backup demo", "Created " + folder);
                return folder;
            }
            if (!folder.exists()) { throw new IOException("Cannot create " + folder); }
            number++;
        }
    }

    /** Inserts damaged rows between good records so recovery after an error is observable. */
    private static void damage(File clean, File damaged) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(clean));
             BufferedWriter writer = new BufferedWriter(new FileWriter(damaged))) {
            writer.write(reader.readLine());
            writer.newLine();
            writer.write("WAIT\t010\t555\tBad age\twrong\tDAY");
            writer.newLine();
            writer.write("HISTORY\t999\t888\tMissing owner\t8\tDAY");
            writer.newLine();
            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line);
                writer.newLine();
            }
        }
        ParkLog.write("Backup demo", "Created damaged copy " + damaged);
    }

    /** Compares every field and position. Person equality alone would only compare IDs. */
    private static boolean sameVisitors(List<Visitor> left, List<Visitor> right) {
        if (left.size() != right.size()) { return false; }
        for (int i = 0; i < left.size(); i++) {
            Visitor a = left.get(i);
            Visitor b = right.get(i);
            if (!a.equals(b) || a.getAge() != b.getAge() || !a.getName().equals(b.getName())
                    || !a.getTicket().equals(b.getTicket())) { return false; }
        }
        return true;
    }

    /** Compares employees by identity and all descriptive fields. */
    private static boolean sameStaff(Staff left, Staff right) {
        if (left == null || right == null) { return left == right; }
        return left.equals(right) && left.getAge() == right.getAge()
                && left.getName().equals(right.getName()) && left.getPosition().equals(right.getPosition());
    }

    /** Verifies every attraction against an independent in-memory source park. */
    private static void compare(Park source, Park copy) {
        AssignmentTwo.verify("fresh park and attraction count", copy != null && source != copy
                && source.all().size() == copy.all().size());
        for (Attraction a : source.all()) {
            Attraction b = copy.find(a.getId());
            AssignmentTwo.verify(a.getName() + " configuration", b != null && a != b
                    && a.getClass() == b.getClass() && a.getName().equals(b.getName())
                    && a.getCycles() == b.getCycles() && a.getBatchSize() == b.getBatchSize());
            AssignmentTwo.verify("operator " + b.getOperator(), sameStaff(a.getOperator(), b.getOperator()));
            b.displayLine();
            b.displayHistory();
            AssignmentTwo.verify("FIFO details and count=" + b.waitingList().size(),
                    sameVisitors(a.waitingList(), b.waitingList()));
            AssignmentTwo.verify("history details and count=" + b.servedSeats(),
                    sameVisitors(a.visitHistory(), b.visitHistory()));
            if (a instanceof Ride) {
                Ride first = (Ride) a;
                Ride second = (Ride) b;
                AssignmentTwo.verify("inspection availability and outcome", first.isOpen() == second.isOpen()
                        && first.getOutcome().equals(second.getOutcome()));
            }
        }
        AssignmentTwo.verify("restored served total", source.getTotal() == copy.getTotal());
    }

    /** Exercises complete, partial and unavailable restores plus a post-restore cycle. */
    static void demonstrate() {
        try {
            File dir = directory();
            File clean = new File(dir, "park.tsv");
            File damaged = new File(dir, "damaged.tsv");
            Park original = AssignmentTwo.workingPark();
            Ride ride = (Ride) original.find("010");
            ride.getOperator().performInspection(ride);
            ride.beginInspection();
            AssignmentTwo.verify("snapshot saved", ParkBackup.save(original, clean));
            RestoreResult result = ParkBackup.load(clean);
            AssignmentTwo.verify("clean restore", result.getSkipped() == 0);
            compare(original, result.getPark());
            Ride restored = (Ride) result.getPark().find("010");
            AssignmentTwo.verify("restored closure enforced", !restored.runCycle());
            restored.finishInspection(Inspection.PASS);
            AssignmentTwo.verify("restored park operates", restored.runCycle());
            AssignmentTwo.verify("missing file handled", ParkBackup.load(new File(dir, "missing.tsv")).getPark() == null);
            AssignmentTwo.verify("directory handled", ParkBackup.load(dir).getPark() == null);
            damage(clean, damaged);
            RestoreResult partial = ParkBackup.load(damaged);
            AssignmentTwo.verify("two damaged rows skipped", partial.getSkipped() == 2);
            List<String> reasons = partial.getSkippedRows();
            AssignmentTwo.verify("physical row numbers and both reasons retained",
                    reasons.get(0).startsWith("Skipped line 2:") && reasons.get(0).contains("wrong")
                    && reasons.get(1).startsWith("Skipped line 3:") && reasons.get(1).contains("999"));
            compare(original, partial.getPark());
        } catch (IOException error) {
            AssignmentTwo.verify("backup fixtures available: " + error.getMessage(), false);
        }
    }
}
