# Concurrency examples in Scala

Each example has its own `mainargs` entry point. Run them from the project root:

```sh
sbt "runMain edu.luc.cs.cs371.concurrency.IOboundTasks --tasks 4 --iterations 10 --delay-ms 500"
sbt "runMain edu.luc.cs.cs371.concurrency.CPUboundTasks --number 1500450271 --tasks 2"
sbt "runMain edu.luc.cs.cs371.concurrency.ThreadSafety --workers 4 --trials 1000"
sbt "runMain edu.luc.cs.cs371.concurrency.DiningPhilosophers --number 5 --delay-ms 10"
```

Append `--help` to any entry point to see its options. The CPU-bound example deliberately uses an inefficient primality test; choose a smaller number for a quick run. The unsafe counter may occasionally give the correct result: races are nondeterministic.

**Dining philosophers runs indefinitely and can deadlock by design.** Stop it with Ctrl-C; it is not a deadlock-free solution.

Run the tests with `sbt test`. Source files use the package `edu.luc.cs.cs371.concurrency` without a matching directory hierarchy.