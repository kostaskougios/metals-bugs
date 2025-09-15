package game.utils

import scala.collection.mutable

import game.utils.LoggerFactory.loggerFor

class DoublingPool[K, V](minStartingCapacity: Int, maxCapacityPerKey: Int, createValue: K => V, freeValue: V => Unit):
  private val logger = loggerFor(this)
  private val pool   = mutable.Map.empty[K, Pool[V]]
  def get(k: K): V   =
    pool.synchronized:
      val p         = pool.getOrElseUpdate(k, createPool(k, minStartingCapacity))
      val v         = p.values.head
      val remaining = p.values.tail
      val pFilled   = if remaining.isEmpty then createPool(k, p.capacity * 2) else p.copy(values = remaining)
      pool.put(k, pFilled)
      v

  private def createPool(k: K, capacity: Int): Pool[V] =
    Pool(List.fill(math.min(capacity, maxCapacityPerKey))(createValue(k)), capacity)

  def refill(): Unit = pool.synchronized:
    for (k, p) <- pool do
      val delta = math.min(10, p.capacity - p.values.size)
      if delta > 0 then pool.put(k, p.copy(values = p.values ++ List.fill(delta)(createValue(k))))

  def destroy(): Unit = pool.synchronized:
    printStats()
    for
      (_, p) <- pool
      v      <- p.values
    do freeValue(v)
    pool.clear()

  def printStats(): Unit = pool.synchronized:
    for (k, p) <- pool do logger.info(s"Pool for $k has ${p.values.size} values and capacity ${p.capacity}")

private case class Pool[V](values: List[V], capacity: Int)
