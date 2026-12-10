package edu.luc.cs.cs371.concurrency

import mainargs.{arg, main, Parser}

/** Adapted from https://gist.github.com/klaeufer/5409867. */
object ThreadSafety:
  val DefaultWorkers: Int = 4
  val DefaultTrials: Int = 1000
  val DefaultSleep: Int = 0

  def runTrial(workers: Int, safe: Boolean, sleep: Int = DefaultSleep): Int =
    require(workers > 0, "workers must be positive")
    require(sleep >= 0, "sleep must be nonnegative")
    var shared = 0
    val lock = new Object
    def increment(): Unit =
      val local = shared
      Thread.sleep(sleep.toLong)
      shared = local + 1
    val threads = (1 to workers).map: _ =>
      new Thread(() => if safe then lock.synchronized(increment()) else increment())
    threads.foreach(_.start())
    threads.foreach(_.join())
    shared

  @main def run(
      @arg(
        short = 'w',
        doc = s"Number of threads per trial (default: $DefaultWorkers)"
      ) workers: Int = DefaultWorkers,
      @arg(
        short = 't',
        doc = s"Number of trials for each variant (default: $DefaultTrials)"
      ) trials: Int = DefaultTrials,
      @arg(
        short = 's',
        doc =
          s"Milliseconds to sleep between reading and writing the counter (default: $DefaultSleep)"
      ) sleep: Int = DefaultSleep
  ): Unit =
    require(workers > 0 && trials > 0, "workers and trials must be positive")
    require(sleep >= 0, "sleep must be nonnegative")
    for safe <- Seq(false, true) do
      val failures = (1 to trials).count(_ => runTrial(workers, safe, sleep) != workers)
      println(
        s"${if safe then "Synchronized" else "Unsynchronized"}: $failures incorrect results out of $trials"
      )

  def main(args: Array[String]): Unit =
    Parser(this).runOrExit(args.toIndexedSeq): Unit
