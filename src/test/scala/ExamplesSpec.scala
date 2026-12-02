package edu.luc.cs.cs371.concurrency

import org.scalatest.funsuite.AnyFunSuite

class ExamplesSpec extends AnyFunSuite:
  test("primality handles small, negative, prime, and composite numbers") {
    for n <- Seq(-7L, 0L, 1L, 4L, 9L, 25L) do assert(!CPUboundTasks.isPrime(n))
    for n <- Seq(2L, 3L, 5L, 97L) do assert(CPUboundTasks.isPrime(n))
  }

  test("synchronized counter retains every increment") {
    for _ <- 1 to 20 do assert(ThreadSafety.runTrial(8, safe = true) == 8)
  }

  test("counter rejects nonpositive worker counts") {
    intercept[IllegalArgumentException] { ThreadSafety.runTrial(0, safe = true) }
  }