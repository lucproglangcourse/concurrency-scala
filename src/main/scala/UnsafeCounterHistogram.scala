package edu.luc.cs.cs371.concurrency

import mainargs.{arg, main, Parser}

/** Repeated unsynchronized read-modify-write operations on a shared counter. */
object UnsafeCounterHistogram:
  val DefaultWorkers: Int = 4
  val DefaultIncrements: Int = 10
  val DefaultTrials: Int = 1000
  val DefaultSleep: Int = 0

  private def maximum(workers: Int, increments: Int): Int =
    require(workers > 0, "workers must be positive")
    require(increments > 0, "increments must be positive")
    val result = workers.toLong * increments.toLong
    require(result < Int.MaxValue, "workers * increments must be less than Int.MaxValue")
    result.toInt

  def runTrial(workers: Int, increments: Int, sleep: Int = DefaultSleep): Int =
    val _ = maximum(workers, increments)
    require(sleep >= 0, "sleep must be nonnegative")
    var counter = 0
    val threads = (1 to workers).map: _ =>
      new Thread(() =>
        for _ <- 1 to increments do
          val previous = counter
          Thread.sleep(sleep.toLong)
          counter = previous + 1
      )
    threads.foreach(_.start())
    threads.foreach(_.join())
    counter

  def frequencies(
      workers: Int,
      increments: Int,
      trials: Int,
      sleep: Int = DefaultSleep
  ): Vector[Int] =
    val max = maximum(workers, increments)
    require(trials > 0, "trials must be positive")
    require(sleep >= 0, "sleep must be nonnegative")
    val counts = Array.fill(max + 1)(0)
    for _ <- 1 to trials do
      val result = runTrial(workers, increments, sleep)
      counts(result) += 1
    counts.toVector

  def renderHistogram(counts: Seq[Int]): String =
    require(counts.nonEmpty && counts.forall(_ >= 0), "counts must be nonempty and nonnegative")
    val total = counts.foldLeft(0L)(_ + _)
    require(total > 0, "at least one trial is required")
    val resultWidth = (counts.size - 1).toString.length
    val countWidth = counts.max.toString.length
    val lines = counts.zipWithIndex.map: (count, result) =>
      val stars = (count.toLong * 50 / total).toInt
      val resultLabel = result.toString.reverse.padTo(resultWidth, ' ').reverse
      val countLabel = count.toString.reverse.padTo(countWidth, ' ').reverse
      s"$resultLabel | $countLabel | ${"*" * stars}"
    lines.mkString("\n")

  @main def run(
      @arg(
        short = 'w',
        doc = s"Number of concurrent threads per trial (default: $DefaultWorkers)"
      ) workers: Int = DefaultWorkers,
      @arg(
        short = 'i',
        doc = s"Number of increments per thread (default: $DefaultIncrements)"
      ) increments: Int = DefaultIncrements,
      @arg(
        short = 't',
        doc = s"Number of sequential trials (default: $DefaultTrials)"
      ) trials: Int = DefaultTrials,
      @arg(
        short = 's',
        doc =
          s"Milliseconds to sleep between reading and writing the counter (default: $DefaultSleep)"
      ) sleep: Int = DefaultSleep
  ): Unit =
    val counts = frequencies(workers, increments, trials, sleep)
    println("Result | Trials | Histogram (50 stars = 100% of trials)")
    println(renderHistogram(counts))

  def main(args: Array[String]): Unit =
    Parser(this).runOrExit(args.toIndexedSeq): Unit
