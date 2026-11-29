# Course Registration System Using Java Collection Framework (JCF)

A console-based academic course enrollment system built in Java using the **Java Collection Framework (JCF)** for fast lookups, duplicate prevention, seat allocation, and automated FIFO waitlist promotion.

## Data Structures Used (JCF)
- **HashMap**: O(1) lookup for students (`studentMap`) and courses (`courseMap`).
- **HashSet**: Prevents duplicate course enrollments per student and tracks unique enrolled students per course.
- **Queue (LinkedList)**: Manages FIFO waitlists when a course reaches full capacity and auto-promotes the next student on drop.
- **ArrayList**: Logs chronological enrollment, drop, and waitlist promotion history.

## How to Compile and Run
```bash
javac -d bin src/model/*.java src/service/*.java src/Main.java
java -cp bin Main
```
