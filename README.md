# Concurrency examples in Scala

Each example has its own `mainargs` entry point. Run them from the project root:

```sh
sbt "runMain edu.luc.cs.cs371.concurrency.IOboundTasks --tasks 4 --iterations 10 --delay-ms 500"
sbt "runMain edu.luc.cs.cs371.concurrency.CPUBoundTasks --number 1500450271 --tasks 2"
sbt "runMain edu.luc.cs.cs371.concurrency.ThreadSafety --workers 4 --trials 1000"
sbt "runMain edu.luc.cs.cs371.concurrency.UnsafeCounterHistogram --workers 4 --increments 10 --trials 1000"
sbt "runMain edu.luc.cs.cs371.concurrency.DiningPhilosophers --number 5 --delay-ms 10"
```

Append `--help` to any entry point to see its options. The CPU-bound example deliberately uses an inefficient primality test; choose a smaller number for a quick run. The unsafe counter may occasionally give the correct result: races are nondeterministic.

`UnsafeCounterHistogram` runs independent trials sequentially, with `workers` threads each performing `increments` unsynchronized increments. Its histogram includes every possible result from zero through `workers * increments`. Each row reports the number of trials and a bar scaled to 50 stars for 100% of trials, rounded down; rare outcomes may therefore have no stars.

All examples support both long and short options:

| Example | Options |
| --- | --- |
| `IOboundTasks` | `--tasks` / `-t`, `--iterations` / `-i`, `--delay-ms` / `-d` |
| `CPUBoundTasks` | `--number` / `-n`, `--tasks` / `-t` |
| `ThreadSafety` | `--workers` / `-w`, `--trials` / `-t` |
| `UnsafeCounterHistogram` | `--workers` / `-w`, `--increments` / `-i`, `--trials` / `-t` |
| `DiningPhilosophers` | `--number` / `-n`, `--delay-ms` / `-d` |

For example:

```sh
sbt "runMain edu.luc.cs.cs371.concurrency.UnsafeCounterHistogram -w 4 -i 10 -t 1000"
```

**Dining philosophers runs indefinitely and can deadlock by design.** Stop it with Ctrl-C; it is not a deadlock-free solution.

Run the tests with `sbt test`. Source files use the package `edu.luc.cs.cs371.concurrency` without a matching directory hierarchy.