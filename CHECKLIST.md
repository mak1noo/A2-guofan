# Brief acceptance checklist

Use the indicated part heading and the named methods to locate the evidence in the running program. Percentages are the rubric weights. The highest published band is HD, 85–100%.

| Criterion | HD evidence to inspect | Implementation and observable result |
|---|---|---|
| Part 1 · 5% | Appropriate Module 3 modelling and identity | AssignmentTwo.people, Person, Staff, Visitor. Full staff and visitor details, explicit and default roles, distinct role namespaces, equal-ID hash consistency, age order 12/22/31, name and ID tie-breaks, invalid ID and age rejected. |
| Part 2 · 15% | Shared attraction model, appropriate inspection contract and polymorphism | AssignmentTwo.inspections, Staff.performInspection, Inspection, Ride, Show, Toilet. Staff assigned and removed. Wheel and facilities each log closed, outcome and open. Show has no inspection capability. |
| Part 3 · 7.5% | Correct unbounded FIFO semantics and observable operations | AssignmentTwo.queue, Attraction.joinLine/takeNext/displayLine. Empty poll, three arrivals, head removed, two remaining in order. |
| Part 4 · 7.5% | Store, search, count and order a growing visit history | AssignmentTwo.history, Attraction.recordVisit/hasVisited/servedSeats/displayHistory/displayByAge/displayByNameTicket. Fresh equal ID found, absent ID missed, count three, both sort orders, original chronology visible again. |
| Part 5 · 12.5% | End-to-end cycle and correct refusal conditions | AssignmentTwo.cycles/cycle/state, Attraction.runCycle, Ride.refusal, Show.refusal. Verified FIFO transfers, cycle deltas and before/after snapshots, both unstaffed refusals, occupied closed ride, full/partial ride, empty ride refusal and staffed empty performance. |
| Part 6 · 7.5% | Keyed registration, lookup and appropriate visitor aggregation | AssignmentTwo.registry, Park.register/find/report. Two types, valid and missing IDs, duplicate registration refused, four wheel seats plus three theatre seats, three distinct visitors. |
| Part 7 · 15% | Complete round trip with controlled and observable recovery | BackupDemo.demonstrate/compare, ParkBackup.save/load. Each attraction has waiting and served visitors. A fresh park matches each person's fields and order, operator, cycles, batch, inspection and total. Restored closure is enforced and the reopened ride operates. Missing file and directory yield a logged failure. A comma-containing position survives the round trip. Two rejected rows retain their physical line numbers and reasons, and later valid data still matches. |
| Part 8 · 10% | Several concurrently scheduled attractions and correct shared state | AssignmentTwo.concurrent, CycleTask.run, SeatCounter.add, CounterTrial.demonstrate. Separate pool workers operate the registered wheel and theatre. After termination the total matches both histories at eight. The two-phase trial prints expected 2, unsafe 1 and synchronized 2. |
| Video · 10% | Explain design decisions clearly, comprehensively and with reasons | VIDEO.md identifies four pillars, every collection, relevant source positions and a worked example. Actual recording, delivery and SCU OneDrive sharing are individual submission steps. |
| Professional practice · 10% | Readable documented code, meaningful development history and sustained time tracking | English Javadoc and event logs throughout src. COMMITS.md gives milestones. Use the actual GitHub history and WakaTime report from your own project work as evidence. |

## Submission items to prepare

- ZIP containing the source project. The requested name here is **A2-guofan.zip**. The brief specifies the MySCU username for the final filename.
- GitHub repository link in the submission comments, with tutor and unit assessor access if private.
- Actual WakaTime report or screenshots named **A2-guofan-WakaTime.png**, **.jpg** or **.pdf**, using the same username convention.
- SCU OneDrive link to the student's own video of at most five minutes.
