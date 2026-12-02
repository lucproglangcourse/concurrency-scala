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
| `IOboundTasks` | `--tasks` / `-t`, `--iterations` / `-i`, `--delay-ms` / `-d`, `--sleep` / `-s` |
| `CPUBoundTasks` | `--number` / `-n`, `--tasks` / `-t` |
| `ThreadSafety` | `--workers` / `-w`, `--trials` / `-t`, `--sleep` / `-s` |
| `UnsafeCounterHistogram` | `--workers` / `-w`, `--increments` / `-i`, `--trials` / `-t`, `--sleep` / `-s` |
| `DiningPhilosophers` | `--number` / `-n`, `--delay-ms` / `-d`, `--sleep` / `-s` |

For example:

```sh
sbt "runMain edu.luc.cs.cs371.concurrency.UnsafeCounterHistogram -w 4 -i 10 -t 1000"
```

`--sleep` takes a nonnegative number of milliseconds. In the counter examples it controls the pause between reading and writing the counter (default 0); in dining philosophers it controls the pause after taking the left fork (default 1). In `IOboundTasks`, it controls the per-iteration delay and overrides `--delay-ms` when supplied; otherwise the existing 500 ms default applies. Dining philosophers' `--delay-ms` still controls the random thinking and eating delays.

**Dining philosophers runs indefinitely and can deadlock by design.** Stop it with Ctrl-C; it is not a deadlock-free solution.

Run the tests with `sbt test`. Source files use the package `edu.luc.cs.cs371.concurrency` without a matching directory hierarchy.