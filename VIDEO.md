# Five-minute explanation outline

Aim for 4 minutes 50 seconds. Open the named files and run the simulation before recording so navigation takes only a few seconds.

| Time | Code or console to show | Explanation to give in your own words |
|---|---|---|
| 0:00–0:30 | AssignmentTwo.main, Part 5 console | Introduce the single-day park. Follow one waiting visitor into history. Point out that a seat counts a visit, so the same person can occupy several seats during the day. |
| 0:30–1:00 | Person constructor, equals, hashCode and Visitor.compareTo | **Encapsulation.** Private final fields and validation protect numeric IDs and nonnegative ages. Show the same number issued to a visitor and an employee. Explain role-scoped identity and how age, name and ID determine presentation order. |
| 1:00–1:30 | Attraction.runCycle, Ride, Show | **Inheritance.** Ride and Show inherit one queue-to-history operation. Show exactly where one visitor leaves the queue, enters history and contributes to the tally. |
| 1:30–2:05 | Inspectable, Staff.performInspection and Ride.refusal | **Abstraction.** The inspection contract expresses closure, result and reopening for both a ride and a toilet. **Polymorphism.** Staff gets the facility name and inspection state through the same interface for both types. The cycle method also dispatches to the concrete ride or show rule. Point to the empty-show log. |
| 2:05–3:00 | Attraction fields, NameTicketOrder.compare, Park.find/report | Explain FIFO Queue backed by LinkedList, with tail insertion and head removal, chronological ArrayList with repeated seats, HashMap ID lookup, and HashSet identity de-duplication. Show the list copies used for sorting and the name/ticket tie-break. Cite the park's seven seats and three distinct people. |
| 3:00–3:55 | ParkBackup.rows/load, BackupDemo.compare, Part 7 console | Trace a header and one WAIT row. Point out the comma in the operator position. Explain why empty performances require a stored cycle count. Point to the two diagnostics retained in RestoreResult, valid records after them, and the restored ride operating after it reopens. |
| 3:55–4:45 | CycleTask.run, SeatCounter.add, AssignmentTwo.concurrent, CounterTrial.demonstrate | Trace one admission into the shared counter. Explain the difference between an attraction's own monitor and the counter shared across attractions. Point to completion at eight seats. Narrate two workers reading zero, both writing one, then contrast the synchronized result of two. |
| 4:45–4:50 | Final console checks | Close on the two independent totals that agreed and what they verify about the simulation. |
