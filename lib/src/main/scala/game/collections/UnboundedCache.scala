package game.collections

import game.fibers.FiberExecutor.fiberExecutor
import game.utils.LoggerFactory.loggerFor

import collection.concurrent.TrieMap

class UnboundedCache[K, V](cleanUpEveryMs: Long, clearIfExceedsSize: Int):
  private val cache = TrieMap.empty[K, V]

  private val logger = loggerFor(this)
  fiberExecutor.submitWithExceptionLogging(logger):
    while true do
      Thread.sleep(cleanUpEveryMs)
      if cache.size > clearIfExceedsSize then
        logger.info(s"Clearing cache because it's too big: ${cache.size}")
        cache.clear()

  def getOrElseUpdate(k: K, f: => V): V =
    cache.getOrElseUpdate(k, f)
