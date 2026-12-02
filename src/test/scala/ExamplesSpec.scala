package edu.luc.cs.cs371.concurrency

import org.scalatest.funsuite.AnyFunSuite

class ExamplesSpec extends AnyFunSuite:
  test("primality handles small, negative, prime, and composite numbers") {
    for n <- Seq(-7L, 0L, 1L, 4L, 9L, 25L) do assert(!CPUBoundTasks.isPrime(n))
    for n <- Seq(2L, 3L, 5L, 97L) do assert(CPUBoundTasks.isPrime(n))
  }

  test("synchronized counter retains every increment") {
    for _ <- 1 to 20 do assert(ThreadSafety.runTrial(8, safe = true) == 8)
  }

  test("counter rejects nonpositive worker counts") {
    intercept[IllegalArgumentException] { ThreadSafety.runTrial(0, safe = true) }
  }

  test("unsafe counter histogram counts sequential trials over the complete result range") {
    val counts = UnsafeCounterHistogram.frequencies(workers = 1, increments = 3, trials = 5)
    assert(counts == Vector(0, 0, 0, 5))
    val concurrent = UnsafeCounterHistogram.frequencies(workers = 4, increments = 5, trials = 20)
    assert(concurrent.size == 21)
    assert(concurrent.sum == 20)
  }

  test("histogram displays zero-frequency results and scales stars against all trials") {
    val lines = UnsafeCounterHistogram.renderHistogram(Seq(0, 1, 3)).split("\n")
    assert(lines(0).trim == "0 | 0 |")
    assert(lines(1).endsWith("*" * 12))
    assert(lines(2).endsWith("*" * 37))
  }

  test("unsafe counter histogram validates its inputs") {
    intercept[IllegalArgumentException] { UnsafeCounterHistogram.frequencies(0, 1, 1) }
    intercept[IllegalArgumentException] { UnsafeCounterHistogram.frequencies(1, 0, 1) }
    intercept[IllegalArgumentException] { UnsafeCounterHistogram.frequencies(1, 1, 0) }
    intercept[IllegalArgumentException] { UnsafeCounterHistogram.frequencies(Int.MaxValue, 2, 1) }
  }

  test("configurable counter sleeps accept nonnegative values and reject negative values") {
    assert(ThreadSafety.runTrial(1, safe = true, sleep = 1) == 1)
    assert(UnsafeCounterHistogram.frequencies(1, 2, 2, sleep = 1) == Vector(0, 0, 2))
    intercept[IllegalArgumentException] { ThreadSafety.runTrial(1, safe = true, sleep = -1) }
    intercept[IllegalArgumentException] { UnsafeCounterHistogram.runTrial(1, 1, sleep = -1) }
    intercept[IllegalArgumentException] { UnsafeCounterHistogram.frequencies(1, 1, 1, sleep = -1) }
    intercept[IllegalArgumentException] { IOboundTasks.run(1, 1, 0, Some(-1)) }
    intercept[IllegalArgumentException] { DiningPhilosophers.run(2, 1, -1) }
  }