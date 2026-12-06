# Harbour Park · PROG2004 Assessment 2

**Project** A2-guofan · Java 17 · console simulation of a single operating day

## Run

From the extracted project directory, using a JDK 17 terminal on macOS or Linux:

```sh
mkdir -p out
javac --release 17 -encoding UTF-8 -Xlint:all -d out src/*.java
java -Dfile.encoding=UTF-8 -cp out AssignmentTwo
```

From Windows PowerShell in the same directory:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = (Get-ChildItem src -Filter *.java).FullName
javac --release 17 -encoding UTF-8 -Xlint:all -d out $sources
if ($LASTEXITCODE -eq 0) { java "-Dfile.encoding=UTF-8" -cp out AssignmentTwo }
```

In an IDE, open the extracted project, mark `src` as the source folder, select JDK 17 and run `AssignmentTwo.main`. Set the working directory to the project root. The program needs write access there for Part 7. It creates a fresh `park-demo-N` directory with a clean and a deliberately damaged TSV file. Use the same file encoding when restoring a backup created on another machine. No command-line arguments or data downloads are needed.

## Project structure and responsibilities

| Source under `src/` | Responsibility |
|---|---|
| AssignmentTwo | Entry point, independent fixtures, console demonstrations and executable checks. |
| Person | Common immutable ID, name, age, identity and readable shared fields. |
| Staff | Position, operator details and inspections through a shared interface. |
| Visitor | Ticket validation and natural age order. |
| NameTicketOrder | Independent name and ticket ordering. |
| Attraction | Operator, FIFO line, chronological history, batch size and cycle lifecycle. |
| Ride | Closure and queue rules for dispatch. |
| Show | Staffed performances, including an empty house. |
| Inspectable | Contract for starting and completing a check and reporting state. |
| Inspection | Shared validation and two-state inspection lifecycle. |
| Toilet | Inspectable facility outside the attraction hierarchy. |
| Park | Keyed registration, lookup and park-level reports. |
| SeatCounter | Shared synchronized seat total for one park. |
| ParkBackup | Emits and reads the tagged text format and handles file and row failures. |
| RestoreResult | Carries the restored park and an ordered, defensively copied list of row diagnostics. |
| BackupDemo | Creates file scenarios and compares every restored domain field. |
| CycleTask | Named worker that runs one attraction's scheduled cycles. |
| CounterTrial | Isolates the shared variables and schedules the lost-update example. |
| TrialUpdate | Retains one worker's observed value between reading and writing. |
| Check | Common validation for IDs, text and integer bounds. |
| ParkLog | One format for observable simulation events. |

`CHECKLIST.md` maps the rubric to evidence. `VIDEO.md` is a timed speaking outline. `COMMITS.md` gives suggested milestones.

## Class relationships

```text
Person
  +-- Staff -------------------- performs inspection on --> Inspectable
  +-- Visitor ------------------ implements Comparable<Visitor>
NameTicketOrder ---------------- implements Comparator<Visitor>

Attraction (abstract)
  +-- Ride --------------------- implements Inspectable, owns Inspection
  +-- Show
Toilet ------------------------- implements Inspectable, owns Inspection
Inspection --------------------- implements Inspectable

Park ---- ID map ----> Attraction ---- optional operator ----> Staff
  |                      |-- FIFO queue --------------------> Visitor
  |                      +-- chronological list ------------> Visitor
  +-- owns SeatCounter <----- registered attractions share this counter

ParkBackup ---- restores ----> RestoreResult ---- contains ----> Park
CycleTask ---- operates -----> Attraction
CounterTrial ---- schedules -> TrialUpdate
```

## Design considerations

### Part 1 · People

1. **Controlled access.** Person fields and role details are private and final. Constructors reject invalid values before returning an instance. A digit-string ID preserves leading zeroes. Getters expose immutable values.
2. **Printable detail.** Each concrete person's `toString` includes the shared fields from `Person.toString` and its own ticket or position. A missing field is visible directly in the Part 1 transcript.
3. **Overloading.** The short staff constructor supplies Operator and the short visitor constructor supplies DAY. Both delegate to the full constructor, so the same checks govern every creation path.
4. **Identity.** Staff and visitors have separate ID namespaces. Final `equals` and `hashCode` use the concrete role and exact digit string. Two visitor instances with the same ID occupy one set entry. A staff member can hold that number independently.
5. **Natural order.** `Visitor.compareTo` compares age, then name, then ID for reproducible ties. The list order is for presentation. If callers supply conflicting ages or names for one visitor ID, the instances are equal by identity but can occupy different presentation positions. Single-day fixture data uses consistent details per individual. Identity operations use hashing or equality.

### Part 2 · Attractions and capabilities

1. **Shared core.** An abstract Attraction owns the queue, history, staffing, batch and cycle count. Its final cycle method protects their relationship. Only concrete kinds can be constructed.
2. **Identifier.** Attraction owns a private final digit string. Park enforces uniqueness on registration and preserves the first registered attraction on a duplicate.
3. **Dispatch.** `runCycle` calls the protected `refusal` method through dynamic dispatch. A ride supplies closure and empty-line reasons. A show accepts either queue state.
4. **Staff association.** An attraction holds an optional Staff reference. Assignment and removal are explicit logged operations. An unstaffed attraction refuses a cycle before changing its line.
5. **Reusable capability.** Ride and Toilet implement Inspectable. Staff accepts that interface, so it uses one inspection routine for both. A composed Inspection object implements the state transitions once.
6. **Contract boundary.** An inspection starts by closing the item. Finishing with a validated outcome records it and reopens the item. Staff reads the inspected item’s name through the interface and includes it alongside availability and last outcome. Queues, staff assignment and cycle counts belong to attractions. The fixed strings DAY/SEASON and PASS/CLEANED are validated at their point of entry.

### Part 3 · Waiting line

1. **Collection choice.** The Queue interface expresses FIFO operations directly. LinkedList grows as needed and supports constant-time insertion at the tail and removal at the head. Each waiting visitor occupies one list node. Removing the head of an ArrayList would shift the remaining entries.
2. **Display order.** Copying the queue to a list follows head-to-tail iteration. Displaying that copy preserves the live line and external changes to the copy cannot move waiting visitors.
3. **Feedback.** A successful join logs full visitor details. A successful poll identifies the visitor leaving. Empty removal logs the empty condition and returns null. Null joins are explicitly refused.

### Part 4 · Visit history

1. **Storage.** ArrayList grows with admissions, preserves arrival in history and accepts duplicates. Repeated service represents separate occupied seats.
2. **Traversal.** An enhanced for loop reads the chronological entries during export. Standard list rendering prints all entries in that same order. The two sorted displays use detached copies.
3. **Membership.** `hasVisited` calls `contains`. The ID-based equality inherited from Person lets a freshly constructed visitor match an earlier admission.
4. **Independent order.** NameTicketOrder compares name first and ticket second, both in case-sensitive string order. The two Sam Lee entries have different tickets. The list sort preserves relative service order for equal keys.

### Part 5 · One cycle

1. **Subtype rule.** The parent checks staffing once, then asks the subtype for a refusal reason. The per-attraction monitor also guards ride closure so a check cannot begin halfway through dispatch.
2. **Batch size.** A positive final instance field permits two rides of the same class to have different capacities. The demonstration uses two seats for the wheel and three for the theatre.
3. **Queue to history.** The parent takes the smaller of capacity and queue length. Each removal feeds exactly one history append. One completed cycle increments the counter once, including a zero-seat show. Refusal occurs before mutation.
4. **Evidence.** Part 5 prints the line, history and cycle count before and after every attempt. It tests missing staff on both kinds, closed and empty rides, full and partial loads and an empty performance.

### Part 6 · Park management

1. **Lookup.** HashMap maps a stable ID directly to the attraction. `find` uses one map lookup, giving expected constant-time access. Report order is obtained separately by sorting a copy of the keys.
2. **Distinct people.** A temporary HashSet unions the histories of every attraction. History preserves repeat visits, while set membership collapses instances with equal IDs.
3. **Equality contract.** An unchanged ID yields unchanged equality and hash code throughout a person's lifetime. The set can locate equivalent objects in the same hash bucket.
4. **Collection trade-offs.** The queue preserves waiting order. The list preserves service order and multiplicity. The set gives uniqueness. The map gives keyed retrieval. Neither hash collection promises display order.

Each attraction contributes one history snapshot to a report. Its seat count, the report total and the distinct visitor set all derive from those same records. Snapshots of different attractions can be taken at different instants during concurrent operation. Part 8 waits for all workers to finish before comparing the histories with the final tally.

### Part 7 · Saving and restoring

1. **Checked failures.** The outer try/catch handles IOException. A separate catch inside the read loop reports an invalid record's line number and reason. Each row is validated before it changes the new park.
2. **Recovery.** A missing, non-regular or unreadable input yields a result with no park. A mid-read I/O failure discards the unfinished reconstruction. A bad record yields a partial recovery. RestoreResult retains each physical line number and reason in file order and derives the skipped count from that list. A missing parent also invalidates its dependent rows. Valid independent rows continue to load. Duplicate attraction headers are rejected and child IDs resolve to the first accepted header.
3. **Closure.** Try-with-resources closes each buffered reader or writer and its underlying file stream. FileWriter opens the target directly and replaces existing content. A write or close failure returns false and may leave an incomplete file. The demo writes into a fresh directory on each run so that an earlier backup remains available.
4. **Observable result.** Save reports the destination and record count. Restore reports accepted and skipped rows, completeness and file path. The demo compares type, ID lookup, configuration, cycles, inspection state, employee fields, all ordered visitor fields and totals, then runs a restored ride.

**File design.** One tagged TSV captures the park in a single file and supports commas in names and positions. The sample operator position “Stage manager, theatre” exercises that case during the round trip. Each physical line is one record. Text validation rejects tabs and line breaks. The following field definitions are in file order:

```text
RIDE      attractionId  name  batchSize  cycles  open  lastOutcome
SHOW      attractionId  name  batchSize  cycles
OPERATOR  attractionId  personId  name  age  position
WAIT      attractionId  personId  name  age  ticket
HISTORY   attractionId  personId  name  age  ticket
```

Each attraction header precedes its child rows. Missing operator rows mean unstaffed. Visit rows contain the complete person fields so one damaged visitor row has a limited recovery cost. Repeated IDs retain identity through equals. The total is rebuilt from history exactly once. A cycle count is saved independently because an empty performance leaves no seat record. The backup captures each attraction under its own lock. The demonstration saves between operating sessions for a whole-park point in time.

### Part 8 · Concurrent operation

1. **Parallel jobs.** A fixed pool receives one named CycleTask per registered attraction. Each job uses the ordinary cycle method. Different attraction monitors allow different attractions to progress independently.
2. **Completion.** Shutdown closes the pool to new jobs. The main thread waits up to 30 seconds for termination. On timeout it requests cancellation and skips the final tally. A successful wait allows the tally to be compared with both histories. Interruption is logged and the interrupt flag restored.
3. **Shared tally.** Each registered attraction adds admissions to the same SeatCounter. A synchronized method protects the entire addition. Part 8 starts at five seats, adds three, and checks eight against the chronological histories. A separate controlled experiment schedules both reads of zero before either write. Two plain updates then store one, while two synchronized additions produce two. The ordering is deliberate and the result is reproducible. Ordinary thread scheduling can also produce accurate unprotected totals by chance.
4. **Execution mechanism.** ExecutorService manages the actual attractions. The small counter experiment uses named Runnable tasks, Thread.start and join to demonstrate one particular interleaving. No sleep duration determines correctness.
