package edu.luc.cs.cs371.concurrency

import mainargs.{Parser, arg, main}

/** Adapted from https://gist.github.com/klaeufer/5409687. */
object CPUBoundTasks:
  // Deliberately checks divisors up to n / 2 to provide a CPU-intensive task.
  def isPrime(n: Long): Boolean =
    if n == 2 then true
    else if n < 2 || n % 2 == 0 then false
    else
      var k = 3L
      while k <= n / 2 do
        if n % k == 0 then return false
        k += 2
      true

  @main def run(
      @arg(short = 'n', doc = "Number to test for primality") number: Long = 1500450271L,
      @arg(short = 't', doc = "Number of primality tests") tasks: Int = 2
  ): Unit =
    require(tasks > 0, "tasks must be positive")
    def work(id: Int): Unit = println(s"Task $id: $number is prime: ${isPrime(number)}")
    def timed(label: String)(block: => Unit): Unit =
      val start = System.nanoTime()
      block
      println(s"$label: ${(System.nanoTime() - start) / 1000000} ms")

    timed("Sequential") { (1 to tasks).foreach(work) }
    timed("Concurrent") {
      val threads = (1 to tasks).map(id => new Thread(() => work(id)))
      threads.foreach(_.start())
      threads.foreach(_.join())
    }

  def main(args: Array[String]): Unit = Parser(this).runOrExit(args)