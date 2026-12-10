package edu.luc.cs.cs371.concurrency

import scala.annotation.nowarn
import munit.FunSuite
import mainargs.Parser

@nowarn("id=E176") // ignore unused warnings in test code
class ExamplesSpec extends FunSuite:
  private def assertHelpDefaults(help: String, defaults: (String, Any)*): Unit =
    for (option, default) <- defaults do
      val line = help.linesIterator.find(_.contains(s" --$option "))
      assert(line.nonEmpty, s"Missing help for --$option in:\n$help")
      assert(
        line.get.contains(s"(default: $default)"),
        s"Incorrect default for --$option: ${line.get}"
      )

  test("CPU-bound help displays defaults from constants"):
    assertHelpDefaults(
      Parser(CPUBoundTasks).helpText(totalWidth = 200),
      "number" -> CPUBoundTasks.DefaultNumber,
      "tasks" -> CPUBoundTasks.DefaultTasks
    )

  test("I/O-bound help displays defaults from constants including the optional override"):
    assertHelpDefaults(
      Parser(IOBoundTasks).helpText(totalWidth = 200),
      "tasks" -> IOBoundTasks.DefaultTasks,
      "iterations" -> IOBoundTasks.DefaultIterations,
      "delay-ms" -> IOBoundTasks.DefaultDelayMs,
      "sleep" -> IOBoundTasks.DefaultSleep
    )

  test("thread safety help displays defaults from constants"):
    assertHelpDefaults(
      Parser(ThreadSafety).helpText(totalWidth = 200),
      "workers" -> ThreadSafety.DefaultWorkers,
      "trials" -> ThreadSafety.DefaultTrials,
      "sleep" -> ThreadSafety.DefaultSleep
    )

  test("unsafe counter histogram help displays defaults from constants"):
    assertHelpDefaults(
      Parser(UnsafeCounterHistogram).helpText(totalWidth = 200),
      "workers" -> UnsafeCounterHistogram.DefaultWorkers,
      "increments" -> UnsafeCounterHistogram.DefaultIncrements,
      "trials" -> UnsafeCounterHistogram.DefaultTrials,
      "sleep" -> UnsafeCounterHistogram.DefaultSleep
    )

  test("dining philosophers help displays defaults from constants without starting threads"):
    assertHelpDefaults(
      Parser(DiningPhilosophers).helpText(totalWidth = 200),
      "number" -> DiningPhilosophers.DefaultNumber,
      "delay-ms" -> DiningPhilosophers.DefaultDelayMs,
      "sleep" -> DiningPhilosophers.DefaultSleep
    )

  test("primality handles small, negative, prime, and composite numbers"):
    for n <- Seq(-7L, 0L, 1L, 4L, 9L, 25L) do assert(!CPUBoundTasks.isPrime(n))
    for n <- Seq(2L, 3L, 5L, 97L) do assert(CPUBoundTasks.isPrime(n))

  test("synchronized counter retains every increment"):
    for _ <- 1 to 20 do assertEquals(ThreadSafety.runTrial(8, safe = true), 8)

  test("counter rejects nonpositive worker counts"):
    intercept[IllegalArgumentException]:
      ThreadSafety.runTrial(0, safe = true)

  test("unsafe counter histogram counts sequential trials over the complete result range"):
    val counts = UnsafeCounterHistogram.frequencies(workers = 1, increments = 3, trials = 5)
    assertEquals(counts, Vector(0, 0, 0, 5))
    val concurrent = UnsafeCounterHistogram.frequencies(workers = 4, increments = 5, trials = 20)
    assertEquals(concurrent.size, 21)
    assertEquals(concurrent.sum, 20)

  test("histogram displays zero-frequency results and scales stars against all trials"):
    val lines = UnsafeCounterHistogram.renderHistogram(Seq(0, 1, 3)).split("\n")
    assertEquals(lines(0).trim, "0 | 0 |")
    assert(lines(1).endsWith("*" * 12))
    assert(lines(2).endsWith("*" * 37))

  test("unsafe counter histogram validates its inputs"):
    intercept[IllegalArgumentException]:
      UnsafeCounterHistogram.frequencies(0, 1, 1)
    intercept[IllegalArgumentException]:
      UnsafeCounterHistogram.frequencies(1, 0, 1)
    intercept[IllegalArgumentException]:
      UnsafeCounterHistogram.frequencies(1, 1, 0)
    intercept[IllegalArgumentException]:
      UnsafeCounterHistogram.frequencies(Int.MaxValue, 2, 1)

  test("configurable counter sleeps accept nonnegative values and reject negative values"):
    assertEquals(ThreadSafety.runTrial(1, safe = true, sleep = 1), 1)
    assertEquals(UnsafeCounterHistogram.frequencies(1, 2, 2, sleep = 1), Vector(0, 0, 2))
    intercept[IllegalArgumentException]:
      ThreadSafety.runTrial(1, safe = true, sleep = -1)
    intercept[IllegalArgumentException]:
      UnsafeCounterHistogram.runTrial(1, 1, sleep = -1)
    intercept[IllegalArgumentException]:
      UnsafeCounterHistogram.frequencies(1, 1, 1, sleep = -1)
    intercept[IllegalArgumentException]:
      IOBoundTasks.run(1, 1, 0, Some(-1))
    intercept[IllegalArgumentException]:
      DiningPhilosophers.run(2, 1, -1)
