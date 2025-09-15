package world.model

import scala.annotation.tailrec

import game.utils.LoggerFactory.loggerFor
import org.easygame.model.Vector3d
import world.model.Navigation.MaxDIsPerHex

class MoveReplay:
  private val logger = loggerFor(this)

  def calcFrame(troopsGame: TroopsGame, replayCache: ReplayCache): TroopsGame =
    replayCache
      .fullyBuild(troopsGame)
      .filter(di => di.isMoving && di.canMove)
      .foldLeft(troopsGame): (troopsGame, di) =>
        move(troopsGame, di)

  private def move(troopsGame: TroopsGame, di: DesignInstance): TroopsGame =
    val uDi = moveDi(troopsGame, di)
    troopsGame |+ uDi

  private def moveDi(troopsGame: TroopsGame, di: DesignInstance): DesignInstance =
    if di.movements.sizeCompare(2) < 0 then
      // reached destination
      di.withMovements(Nil)
    else
      val (atPos, movementsLeft, isBlocked) = doMoveDi(troopsGame, di, 1, di.movements.reverse, di.position)
      di.moving(troopsGame.time, movementsLeft.head.to, movementsLeft.take(2).reverse, atPos, movementsLeft.reverse, isBlocked)

  @tailrec
  final private def doMoveDi(
      troopsGame: TroopsGame,
      di: DesignInstance,
      frames: Int,
      movements: List[Movement],
      diPosition: Vector3d
  ): (Vector3d, List[Movement], Boolean) =
    if movements.sizeCompare(2) < 0 then (di.position, movements, false)
    else
      val toCoords             = movements.tail.head.to
      val disAtTargetCoords    = troopsGame.diMap(toCoords)
      val isOccupied           = disAtTargetCoords.size >= MaxDIsPerHex
      val moveCost             = troopsGame.map(di.coords).moveCost
      val multiTroopAdjustVec  = if disAtTargetCoords.nonEmpty then
        val idx = (di :: disAtTargetCoords).sortBy(_.id).indexWhere(_ `=id=` di)
        val d   = (idx - 0.5) * Grid.Dx / 2
        Vector3d(d, 0, d)
      else Vector3d.Zero
      val toPosition           = if isOccupied then movements.head.to.toWorldXYZ else toCoords.toWorldXYZ + multiTroopAdjustVec
      val speed                = calcSpeed(di, toPosition, moveCost)
      val stepsToReachToCoords = di.position.stepsToPassBy(toPosition, speed)
      if !isOccupied && stepsToReachToCoords < frames then doMoveDi(troopsGame, di, frames - stepsToReachToCoords, movements.tail, toCoords.toWorldXYZ)
      else
        val atPos = diPosition.addButDontMovePastThis(speed, toPosition)
        (atPos, movements, isOccupied)

  def calcSpeed(di: DesignInstance, to: Vector3d, moveCost: Double): Vector3d =
    val dv  = to - di.position
    val max = dv.abs.maxCoord
    if max == 0.0 then Vector3d.Zero
    else
      val direction = dv / max
      val speed     = di.activeMoveCapability.offRoadSpeed / 25.0
      Vector3d(
        speed / moveCost,
        speed / moveCost,
        speed / moveCost
      ) * direction

  private var lastBlockedMovementCalculated: Option[Int]              = None
  def recalcBlockedDIMovement(tg: TroopsGame): Option[DesignInstance] =
    val last = tg.diMap.designInstancesIterable
      .find(di =>
        di.isMovementBlocked && di.movementBlockedTime.time + 120 < tg.time.time
          && di.movements.sizeCompare(2) > 0 && !lastBlockedMovementCalculated.contains(di.id)
      )
      .map: di =>
        logger.info(s"recalculating movements for blocked di ${di.id} - ${di.name}")
        di.aiMoveTo(tg, di.movements.head.to)
    lastBlockedMovementCalculated = last.map(_.id)
    last
