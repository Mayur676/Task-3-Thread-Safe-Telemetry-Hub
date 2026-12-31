# Task 3: Thread-Safe Telemetry Hub

Counting the readings of 24 milk coolers (6 gateway files) with one thread and with six threads.
All data is synthetic.

## Files
| File | What it does |
| --- | --- |
| `OneThreadCounter.java` | Steps 1-2: reads the six files one after another |
| `SixThreadsUnsafe.java` | Steps 3-4: six threads, one normal `int` (wrong on purpose) |
| `SixThreadsSafe.java` | Step 5: `AtomicInteger` and `ConcurrentHashMap` |

## How to run (JDK 17 or newer, from this folder)
    java OneThreadCounter.java
    java SixThreadsUnsafe.java
    java SixThreadsSafe.java

A "reading" here means every non-empty data line, including re-sent and damaged lines.

In `SixThreadsUnsafe.java`, `total++` is written as separate read and write steps with
`Thread.yield()` between them. This makes the race easy to see.

## Results of ten runs
One-thread count: **11617**

| Run | Six threads, int | Six threads, AtomicInteger |
| --- | --- | --- |
| 1 | | |
| 2 | | |
| 3 | | |
| 4 | | |
| 5 | | |
| 6 | | |
| 7 | | |
| 8 | | |
| 9 | | |
| 10 | | |

## What went wrong, and why AtomicInteger helps
Adding one to a normal `int` looks like a single action, but it is really three: read the value,
add one, and write it back. All six threads use the same variable. Two threads can read the same
old value, for example 100. Both then write 101, so one reading is lost. This depends on how the
threads are scheduled, so the wrong total can change between runs. `AtomicInteger` does the
read, add and write as one step that other threads cannot break into. Every reading is therefore
counted, and the total matches the one-thread result. `ConcurrentHashMap.merge` protects the
count of each cooler in the same way.
