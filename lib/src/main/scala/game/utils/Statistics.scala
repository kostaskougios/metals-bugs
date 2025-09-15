package game.utils

import scala.collection.concurrent.TrieMap

import game.fibers.FiberExecutor.fiberExecutor
import game.utils.LoggerFactory.namedLogger

object Statistics:
  private val logger = namedLogger("Stats")
  private val m      = TrieMap.empty[String, Int]

  def clear(): Unit = m.clear()

  def inc(name: String): Unit = inc(name, 1)

  def inc(name: String, by: Int): Unit = m.updateWith(name):
    case Some(count) => Some(count + by)
    case None        => Some(by)

  def inc(names: IterableOnce[String]): Unit = for n <- names.iterator do inc(n)

  private val Headers = Seq("Name", "Count")
  // this is lazy so that it can be started only when the game is running
  val statsFiber      = fiberExecutor.submitWithExceptionLogging(logger):
    Thread.currentThread().setName("Statistics Logger")
    while true do
      Thread.sleep(1000)
      logger.info(s"All times in nanos/1000, stats for last 100 calls\n$toStatisticsString")

  def toStatisticsString: String =
    val rows =
      for (name, count) <- m.toList.sortBy(_._2).reverse
      yield Seq(name, StringUtils.format(count.toLong))
    layoutz.table(Headers, rows).render
