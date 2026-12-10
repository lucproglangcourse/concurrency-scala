package edu.luc.cs.cs371.concurrency

import mainargs.{arg, main, Parser}

/** Adapted from https://gist.github.com/klaeufer/5409687. */
object CPUBoundTasks:
  val DefaultNumber: Long = 1500450271L
  val DefaultTasks: Int = 2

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
      @arg(
        short = 'n',
        doc = s"Number to test for primality (default: $DefaultNumber)"
      ) number: Long = DefaultNumber,
      @arg(short = 't', doc = s"Number of primality tests (default: $DefaultTasks)") tasks: Int =
        DefaultTasks
  ): Unit =
    require(tasks > 0, "tasks must be positive")
    def work(id: Int): Unit = println(s"Task $id: $number is prime: ${isPrime(number)}")
    def timed(label: String)(block: => Unit): Unit =
      val start = System.nanoTime()
      block
      println(s"$label: ${(System.nanoTime() - start) / 1000000} ms")

    timed("Sequential"):
      (1 to tasks).foreach(work)
    timed("Concurrent"):
      val threads = (1 to tasks).map(id => new Thread(() => work(id)))
      threads.foreach(_.start())
      threads.foreach(_.join())

  def main(args: Array[String]): Unit =
    Parser(this).runOrExit(args.toIndexedSeq): Unit
