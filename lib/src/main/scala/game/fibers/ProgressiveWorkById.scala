package game.fibers

import scala.collection.concurrent.TrieMap

import game.fibers.FiberExecutor.fiberExecutor
import game.utils.LoggerFactory.loggerFor

class ProgressiveWorkById[ID, OUT](whenSubmittingRemoveExisting: (ID, ID) => Boolean):
  private var outList: List[OUT] = Nil
  private var outIds: List[ID]   = Nil
  private val calculationsById   = TrieMap.empty[ID, () => Option[OUT]]
  private val logger             = loggerFor(this)
  private var terminateFlag      = false

  def submit(id: ID)(f: () => Option[OUT]) =
    calculationsById.keys
      .filter(k => whenSubmittingRemoveExisting(id, k))
      .foreach: k =>
        calculationsById -= k
    calculationsById += (id -> f)

  def submittedIds: List[ID] = synchronized:
    outIds ++ calculationsById.keys

  def cancelWork(): Unit = synchronized:
    calculationsById.clear()
    outIds = Nil
    outList = Nil

  def terminate(): Unit = terminateFlag = true

  def getAndClearResults(): List[OUT] =
    synchronized:
      val r = outList
      outList = Nil
      outIds = Nil
      r

  protected def startWorker(): Fiber[Unit] =
    fiberExecutor.submitWithExceptionLogging(logger):
      while !terminateFlag do
        if calculationsById.isEmpty then Thread.sleep(16)
        else
          val (id, f) = calculationsById.head
          val outOpt  = f()
          for out <- outOpt do
            synchronized:
              outList = out :: outList
              outIds = id :: outIds
              calculationsById -= id

object ProgressiveWorkById:
  def apply[ID, OUT](whenSubmittingRemoveExisting: (ID, ID) => Boolean): ProgressiveWorkById[ID, OUT] =
    val w = new ProgressiveWorkById[ID, OUT](whenSubmittingRemoveExisting)
    w.startWorker()
    w
