package edu.luc.cs.cs371.concurrency

import mainargs.{Parser, arg, main}

/** Adapted from https://gist.github.com/klaeufer/5409867. */
object ThreadSafety:
  def runTrial(workers: Int, safe: Boolean): Int =
    require(workers > 0, "workers must be positive")
    var shared = 0
    val lock = new Object
    def increment(): Unit =
      val local = shared
      Thread.sleep(0)
      shared = local + 1
    val threads = (1 to workers).map { _ =>
      new Thread(() => if safe then lock.synchronized { increment() } else increment())
    }
    threads.foreach(_.start())
    threads.foreach(_.join())
    shared

  @main def run(
      @arg(short = 'w', doc = "Number of threads per trial") workers: Int = 4,
      @arg(short = 't', doc = "Number of trials for each variant") trials: Int = 1000
  ): Unit =
    require(workers > 0 && trials > 0, "workers and trials must be positive")
    for safe <- Seq(false, true) do
      val failures = (1 to trials).count(_ => runTrial(workers, safe) != workers)
      println(s"${if safe then "Synchronized" else "Unsynchronized"}: $failures incorrect results out of $trials")

  def main(args: Array[String]): Unit = Parser(this).runOrExit(args)