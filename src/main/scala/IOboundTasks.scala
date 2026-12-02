package edu.luc.cs.cs371.concurrency

import mainargs.{Parser, arg, main}

/** Adapted from https://gist.github.com/klaeufer/5409800. */
object IOBoundTasks:
  @main def run(
      @arg(short = 't', doc = "Number of tasks") tasks: Int = 4,
      @arg(short = 'i', doc = "Iterations per task") iterations: Int = 10,
      @arg(short = 'd', doc = "Sleep per iteration in milliseconds (overridden by --sleep)") delayMs: Int = 500,
      @arg(short = 's', doc = "Sleep per iteration in milliseconds; overrides --delay-ms") sleep: Option[Int] = None
  ): Unit =
    require(tasks > 0 && iterations > 0 && delayMs >= 0, "tasks and iterations must be positive; delay must be nonnegative")
    require(sleep.forall(_ >= 0), "sleep must be nonnegative")
    val effectiveSleep = sleep.getOrElse(delayMs)

    def work(id: Int): Unit =
      for i <- 1 to iterations do
        Thread.sleep(effectiveSleep.toLong)
        println(s"$i : task $id")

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