package world.model

import game.fibers.Worker
import game.utils.LoggerFactory.loggerFor
import world.generator.RandomNumberGenerator
import world.util.CoordsXZCache

final case class Replay(
    rng: RandomNumberGenerator
):
  private val coordsXZCache         = CoordsXZCache()
  private val moveReplay            = MoveReplay()
  private val buildReplay           = BuildReplay(coordsXZCache)
  private val battleReplay          = BattleReplay(rng)
  private val logisticsReplay       = LogisticsReplay(coordsXZCache)
  private val gatherReplay          = GatherReplay(coordsXZCache)
  private val battleReplayTargeting = BattleReplayTargeting(coordsXZCache, moveReplay)
  private val economyReplay         = EconomyReplay()
  private val manufactureReplay     = ManufactureReplay()

  // TODO: make sure this is shut down when ServerGame ends
  private val cacheWorker           = Worker.submitWithExceptionLogging[TroopsGame, ReplayCache](Replay.logger)(ReplayCache.apply)
  private val targetingWorker       = Worker.submitWithExceptionLogging[(TroopsGame, ReplayCache), TargetingResults](Replay.logger): (tg, replayCache) =>
    battleReplayTargeting.findTargets(tg, replayCache)
  private val blockedMovementWorker = Worker.submitWithExceptionLogging[TroopsGame, Option[DesignInstance]](Replay.logger): tg =>
    Thread.sleep(1000)
    moveReplay.recalcBlockedDIMovement(tg)

  def calcStates(troopsGame: TroopsGame): TroopsGame =
    cacheWorker.setInOnlyIfInIsNotSetAlready(troopsGame)
    val replayCache = cacheWorker.lastOut
    targetingWorker.setInOnlyIfInIsNotSetAlready((troopsGame, replayCache))

    val animTG        = animate(troopsGame)
    val buildTG       = buildReplay.calcFrame(animTG, replayCache)
    val logisticsTG   = logisticsReplay.calcFrame(buildTG, replayCache)
    val movedTG       = moveReplay.calcFrame(logisticsTG, replayCache)
    val attackTG      = battleReplay.calcFrame(movedTG, replayCache, targetingWorker.consumeOut.getOrElse(Nil))
    val gatherTG      = gatherReplay.calcStep(attackTG, replayCache)
    val economyTG     = economyReplay.calcStep(gatherTG, replayCache)
    val manufactureTG = manufactureReplay.calcStep(economyTG, replayCache)

    val uTg = applyBlockedMovement(manufactureTG)
    val i   = troopsGame.time.time % 2
    if i == 0 then cacheWorker.newIn(uTg)
    if i == 1 then targetingWorker.newIn((uTg, replayCache))
    uTg

  def applyBlockedMovement(tg: TroopsGame): TroopsGame =
    val uTg = blockedMovementWorker.consumeOutNoWait match
      case Some(Some(di)) =>
        tg.refOpt(di) match
          case Some(cDi) => if cDi.isMovementBlocked then tg |+ cDi.withMovements(di.movements).movementUnblocked else tg
          case None      => tg
      case _              => tg
    blockedMovementWorker.newIn(uTg)
    uTg

  def animate(tg: TroopsGame): TroopsGame =
    val uDis = tg.diMap.designInstancesIterable.map: di =>
      val uPis = di.thisAndChildrenDeep
        .filter(_.animators.nonEmpty)
        .map: pi =>
          pi.animators.foldLeft(pi): (pi, animator) =>
            val AnimateResults(continue, uPi) = animator.animate(tg.time, di, pi)
            if continue then uPi else uPi |- animator
      di |++ uPis
    tg.withDiMap(DesignInstancesMap(uDis.toSeq))

object Replay:
  val Dt     = 1.0 / 1000.0
  val logger = loggerFor(this)

  val RunOnceEveryFrames       = 60
  val RunOnceEveryFramesFactor = 1.0 / RunOnceEveryFrames
  val EconomyRunsAt            = 0
  val GatherRunsAt             = 15
  val ManufactureRunsAt        = 30
