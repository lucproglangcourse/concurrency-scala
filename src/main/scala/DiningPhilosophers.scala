package edu.luc.cs.cs371.concurrency

import java.util.concurrent.locks.ReentrantLock
import scala.util.Random
import mainargs.{arg, main, Parser}

/** Adapted from https://gist.github.com/klaeufer/39d03158c4b766ce3c1c669f0d8ab930. */
object DiningPhilosophers:
  val DefaultNumber: Int = 5
  val DefaultDelayMs: Int = 10
  val DefaultSleep: Int = 1

  @main def run(
      @arg(short = 'n', doc = s"Number of philosophers (default: $DefaultNumber)") number: Int =
        DefaultNumber,
      @arg(
        short = 'd',
        doc =
          s"Exclusive upper bound for thinking and eating delays in milliseconds (default: $DefaultDelayMs)"
      ) delayMs: Int = DefaultDelayMs,
      @arg(
        short = 's',
        doc = s"Milliseconds to sleep after acquiring the left fork (default: $DefaultSleep)"
      ) sleep: Int = DefaultSleep
  ): Unit =
    require(number >= 2 && delayMs > 0, "number must be at least 2 and delay must be positive")
    require(sleep >= 0, "sleep must be nonnegative")
    val forks = Array.fill(number)(new ReentrantLock())
    val philosophers = (0 until number).map: i =>
      new Thread(() =>
        val left = forks(i)
        val right = forks((i + 1) % number)
        while true do
          println(s"$i thinking")
          Thread.sleep(Random.nextInt(delayMs).toLong)
          println(s"$i hungry, waiting for left fork $i")
          left.lock()
          try
            Thread.sleep(sleep.toLong)
            println(s"$i got left, now waiting for right fork ${(i + 1) % number}")
            right.lock()
            try
              println(s"$i eating")
              Thread.sleep(Random.nextInt(delayMs).toLong)
            finally right.unlock()
          finally left.unlock()
      )
    philosophers.foreach(_.start())
    philosophers.foreach(_.join())

  def main(args: Array[String]): Unit =
    Parser(this).runOrExit(args.toIndexedSeq): Unit
