package world.model

import game.model.containsSameId
import org.easygame.maths.MathExt.Pi
import org.easygame.maths.MathExt.min
import org.easygame.model.Vector3d
import world.generator.RandomNumberGenerator
import world.model.BattleReplayShooting.DestroyedRotationRoot
import world.model.Grid.*
import world.model.capabilities.AttackCapability
import world.model.ordnance.OrdnanceDef

class BattleReplayShooting(rng: RandomNumberGenerator):
  def moveOrdnance(troopsGame: TroopsGame): TroopsGame =
    val fos = troopsGame.battleground.firedOrdinances
      .map: fo =>
        fo.moveBy(fo.speed)
      .filter: fo =>
        fo.remainingDistanceToTravel > 0
    troopsGame.withFiredOrdinances(fos)

  def ordnanceHits(troopsGame: TroopsGame, replayCache: ReplayCache): TroopsGame =
    val time         = troopsGame.time
    val hitBoxes     = replayCache.diHitBoxes
    val (hits, miss) =
      troopsGame.battleground.firedOrdinances
        .map: fo =>
          val hexesHit = troopsGame.hexHitBoxesIfInside(fo.position)
          val hits     = hitBoxes
            .firstHit(fo.position, _.model.di `!=id` fo.shooter)
          (fo, hexesHit ++ hits)
        .partition:
          case (_, hits) => hits.nonEmpty

    val tgh = hits.foldLeft(troopsGame):
      case (troopsGame, (fo, hits)) =>
        val hit = hits.head
        val tg  = troopsGame.create(id => Explosion(id, time, fo.ordnanceDef.explosionDef, fo.position))
        hit.model match
          case DiPi(hitDi, hitPi, _) =>
            val damagedPart = damagePart(time, fo, hitDi, hitPi)
            val uHitDi      = hitDi |+ damagedPart
            val newHitDi    = if uHitDi.isDestroyed || !uHitDi.canMove then uHitDi.clearMovements else uHitDi
            tg |+ newHitDi
          case _                     => tg

    tgh.withFiredOrdinances(miss.map(_._1))

  def damagePart(time: ReplayTime, fo: FiredOrdnance, di: DesignInstance, pi: PartInstance): PartInstance =
    val ordDef              = fo.ordnanceDef
    val partDef             = pi.partDef
    val ac                  = partDef.activeArmourCapability
    val damagePerHit        = ac.damagePerHit(ordDef)
    val distanceTraveled    = fo.shooterCoordsAtTimeOfShoot.distanceXZ(fo.coords)
    val accuracyPerDistance = fo.shotByAttackCapability.accuracyAt(distanceTraveled)
    val damageModifier      = accuracyPerDistance.damageModifier
    val r                   = rng.next() / 2 + 0.5
    val d                   = r * damagePerHit * damageModifier
    val dPi                 = pi.damaged(time, d)
    if dPi.isDestroyedOnlyThisPart then
      val explosionSpeed = fo.speed * (min(fo.ordnanceDef.spaceOccupied, 2.0) / 4)
      val uPi            = dPi.withChildren(dPi.children.map: cpi =>
        val prs      = di.worldPositionRotationScaleOf(cpi)
        val velocity = explosionSpeed.positionRotated(Vector3d(0, rng.next() - 0.5, 0))
        cpi.explode(time, velocity, prs))
      if !di.isRoot(uPi) then
        val prs = di.worldPositionRotationScaleOf(uPi)
        uPi.explode(time, explosionSpeed, prs)
      else uPi.withRotation(dPi.rotation + DestroyedRotationRoot)
    else dPi

  private def pickOrdnanceToFire(loadOrdnanceFromPI: PartInstance, cap: AttackCap): Option[ItemLoad] =
    // TODO: pick appropriate ordnance
    loadOrdnanceFromPI.load.items.find(ol => ol.hasAtLeast1 && cap.cap.ordnance.containsSameId(ol.itemAs))

  def shoot(
      troopsGame: TroopsGame,
      cap: AttackCap,
      target: Target
  ) =
    val time        = troopsGame.time
    val targetDiRef = target.diRef
    val targetPiRef = target.piRef
    (for
      shooterDI0         <- troopsGame.refOpt(cap.attackerDiRef)
      loadOrdnanceFromPI <- shooterDI0.partInstancesWithLoad.find(_.load.hasAtLeastOneOfAnyOf(cap.cap.ordnance))
      ordnanceLoadToFire <- pickOrdnanceToFire(loadOrdnanceFromPI, cap)
    yield
      // reduce the ammo that is used from the part that we loaded it
      val updatedOrdnanceLoadToFirePI = loadOrdnanceFromPI |+ ordnanceLoadToFire.removeOne
      val shooterDI                   = shooterDI0 |+ updatedOrdnanceLoadToFirePI
      val updatedShooterDI0           = shooterDI.withRotatedPartFacing(shooterDI.ref(cap.attackerPiRef), target.targetPiPosAfterMoving)
      val updatedFiringPI             = updatedShooterDI0.ref(cap.attackerPiRef).withLastTarget(DiPiRef(targetDiRef, targetPiRef)).withLastFired(time)
      val updatedShooterDI            = updatedShooterDI0 |+ updatedFiringPI

      troopsGame.create: id =>
        val targetPosAfterAccuracy = accuracy(target.shooterPiPosition, target.targetPiPosAfterMoving, cap.cap, shooterDI0.isMoving)
        val (speed, _)             = target.shooterPiPosition.dSpeed(targetPosAfterAccuracy, ordnanceLoadToFire.itemAs[OrdnanceDef].speed)
        FiredOrdnance(
          id,
          shooterDI.toRef,
          shooterDI.coords,
          cap.cap,
          targetDiRef,
          ordnanceLoadToFire.itemAs,
          target.shooterPiPosition,
          targetPosAfterAccuracy,
          speed,
          Vector3d.NormalOnX.withY(target.shooterPiPosition.rotationOnYAngleToFace(target.targetPiPosAfterMoving)),
          time,
          cap.cap.maxDistance * 3 * Grid.Dx
        )
      |+ updatedShooterDI
    ).getOrElse(troopsGame)

  def accuracy(startPosition: Vector3d, targetPos: Vector3d, cap: AttackCapability, isShooterMoving: Boolean): Vector3d =
    val distance               = startPosition.toCoordsXZ.distanceXZ(targetPos.toCoordsXZ)
    val movingAccuracyModifier = if isShooterMoving then cap.movingAccuracyModifier else 1.0
    val accPerDistance         = cap.accuracyAt(distance)
    val acc                    = 1 - accPerDistance.accuracy
    def nextAcc                = (0.5 - rng.next()) * acc / movingAccuracyModifier // the higher, the less accurate
    val accVector              = Vector3d(nextAcc * Dx * 2, nextAcc * Dy * 2, nextAcc * Dz * 2)
    targetPos + accVector

object BattleReplayShooting:
  val DestroyedRotationRoot = Vector3d(Pi / 8, Pi / 8, Pi / 2)
