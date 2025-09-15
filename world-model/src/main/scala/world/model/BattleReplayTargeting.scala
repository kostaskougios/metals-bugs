package world.model

import game.utils.Timings
import org.easygame.model.Vector3d
import world.model.BattleReplay.FiringNodeName
import world.model.design.PartDef
import world.model.ordnance.OrdnanceDef
import world.util.CoordsXZCache

// these are not calculated for every frame
type TargetingResults = List[(AttackCap, Target)]

class BattleReplayTargeting(coordsXZCache: CoordsXZCache, moveReplay: MoveReplay):

  def findTargets(troopsGame: TroopsGame, replayCache: ReplayCache): TargetingResults = Timings.trackTimingStats("findTargets"):
    for
      attackerDi <- replayCache.fullyBuild(troopsGame)
      attackerPi <- attackerDi.notDestroyedPartsIncludingThisIfNotDestroyed if attackerPi.isReadyToFire(troopsGame.time)
      c        = attackerPi.attackCapability
      coordsXZ = attackerDi.coords.toXZ
      nearByXZ = coordsXZCache.nearbyXZ(coordsXZ, c.minDistance, c.maxDistance, troopsGame.map)
      cap      = AttackCap(troopsGame.ref(attackerDi.player), attackerDi.toRef, attackerPi.toRef, c, nearByXZ)
      target <- findTarget(troopsGame, replayCache, attackerDi, attackerPi, cap)
    yield (cap, target)

  def findTarget(troopsGame: TroopsGame, replayCache: ReplayCache, attackerDi: DesignInstance, attackerPi: PartInstance, cap: AttackCap): Option[Target] =
    // TODO: find target as per ammunition
    val targets = possibleTargetsSortedByDistance(troopsGame, replayCache, attackerDi, attackerPi, cap)
    sortTargetsAsPerAttackOrders(attackerDi, attackerPi, targets)
      .find: target =>
        notBlockedLineOfSightTo(target, troopsGame, replayCache, attackerDi, attackerPi)

  def possibleTargetsSortedByDistance(
      troopsGame: TroopsGame,
      replayCache: ReplayCache,
      attackerDi: DesignInstance,
      attackerPi: PartInstance,
      cap: AttackCap
  ): Iterator[TargetCalc] =
    val attacker = cap.player
    replayCache
      .designInstancesIn(troopsGame, cap.nearByXZ)
      .filter: di =>
        troopsGame.ref(di.player).isEnemyOf(attacker.toRef) && !di.isDestroyed
      .toSeq
      .sortBy(di => di.position.distance(attackerDi.position))
      .iterator
      .flatMap: targetDi =>
        val ordnance                = cap.cap.ordnance.head // TODO: different speeds for different ordinances
        val targetDiAtTimeOfImpact  = calcTargetDiAtTimeOfImpact(troopsGame, attackerDi.position, targetDi, ordnance)
        val targetPos               = targetDiAtTimeOfImpact.position
        // this can be the turret that the firingPI sits on top, or the firingPI itself
        val updatedShooterDI        = attackerDi.withRotatedPartFacing(attackerPi, targetPos)
        // retrieve the updated (rotated maybe) firing PI
        val updatedFiringPI         = updatedShooterDI.ref(cap.attackerPiRef)
        val startPosition           = updatedShooterDI.worldPositionOfPart(updatedFiringPI, FiringNodeName)
        // now we'll be more accurate reg where the target will be
        val targetDiAtTimeOfImpact2 = calcTargetDiAtTimeOfImpact(troopsGame, startPosition, targetDi, ordnance)
        targetDi.notDestroyedPartsIncludingThisIfNotDestroyed.map: targetPi =>
          val targetPiAtTimeOfImpact2 = targetDiAtTimeOfImpact2.ref(targetPi)
          val targetPos2 = targetDiAtTimeOfImpact2.position + targetDiAtTimeOfImpact2.relativePositionOfPartFromThisPart(targetPiAtTimeOfImpact2, Nil)
          TargetCalc(targetDi, targetPi, startPosition, targetPos2)

  def notBlockedLineOfSightTo(
      target: TargetCalc,
      troopsGame: TroopsGame,
      replayCache: ReplayCache,
      attackerDi: DesignInstance,
      attackerPi: PartInstance
  ): Boolean =
    // we need to rotate the potentially-firing part towards the target because sometimes unrotated it doesn't have line of sight to the target
    val updatedAttackerDI  = attackerDi.withRotatedPartFacing(attackerPi, target.targetPiPosAfterMoving)
    val shootingPiPosition = updatedAttackerDI.worldPositionOfPart(attackerPi, FiringNodeName)
    val attacker           = troopsGame.ref(attackerDi.player)

    val firstHit = replayCache.hitsFirst(troopsGame, shootingPiPosition, target.targetPiPosAfterMoving):
      case _: Hex | _: Landmark => true
      case DiPi(di, _, _)       => di `!=id` attackerDi

    val blockedLineOfSightToTarget = firstHit
      .exists:
        case _: Hex | _: Landmark => true
        case DiPi(di, _, _)       => attacker.isFriendly(di.player) // no friendly fire.

    !blockedLineOfSightToTarget

  def sortTargetsAsPerAttackOrders(
      attackerDi: DesignInstance,
      attackerPi: PartInstance,
      targetsSortedByDistanceAndSize: Iterator[TargetCalc]
  ): Iterator[TargetCalc] =
    // sort by distance & size and use this as the base collection that will be further sorted according to attackOrder
    val attackOrderSorted = attackerPi.orders.attackOrder match
      case AttackOrder.Closest          => targetsSortedByDistanceAndSize
      case AttackOrder.MostDangerous    =>
        val ac = attackerDi.rootPartInstance.armourCapability
        targetsSortedByDistanceAndSize.toSeq
          .sortBy: t =>
            t.pi.activeAttackCapability.ordnance.map(attackingOrdDef => ac.damagePerHit(attackingOrdDef)).maxOption.getOrElse(0.0)
          .reverseIterator
      case AttackOrder.EasiestToDestroy =>
        val attackCap = attackerPi.activeAttackCapability
        targetsSortedByDistanceAndSize.toSeq
          .sortBy: t =>
            attackCap.ordnance
              .map: o =>
                // take the one with the max damage the attacker will do and also the one which is more damaged
                val targetArmCap = t.pi.armourCapability
                t.pi.damage * targetArmCap.damagePerHit(o) * (targetArmCap.againstHardAttack + targetArmCap.againstSoftAttack) / 2
              .maxOption
              .getOrElse(0.0)
          .reverseIterator

    def keepOnly(s: Iterator[TargetCalc], f: PartDef => Boolean) =
      val (first, last) = s.partition(t => f(t.pi.partDef))
      first ++ last

    attackerPi.orders.attackPart match
      case AttackPart.Any     => attackOrderSorted
      case AttackPart.Body    =>
        keepOnly(attackOrderSorted, _.isBody)
      case AttackPart.Tracks  =>
        keepOnly(attackOrderSorted, _.isTrack)
      case AttackPart.Weapons =>
        keepOnly(attackOrderSorted, _.isWeapon)

  def calcTargetDiAtTimeOfImpact(
      troopsGame: TroopsGame,
      shooterPosition: Vector3d,
      targetDi: DesignInstance,
      ordnance: OrdnanceDef
  ): DesignInstance =
    if targetDi.isMoving && targetDi.movements.tail.nonEmpty then
      val framesToHitTarget = shooterPosition.stepsToReachTarget(targetDi.position, ordnance.speed)
      val moveCost          = troopsGame.map(targetDi.coords).moveCost
      val speed             = moveReplay.calcSpeed(targetDi, targetDi.movements.tail.head.to.toWorldXYZ, moveCost)
      val expectedPos       = targetDi.position + speed * framesToHitTarget
      targetDi.withPosition(expectedPos)
    else targetDi

trait Target:
  def diRef: DesignInstanceRef
  def piRef: PartInstanceRef
  def shooterPiPosition: Vector3d
  def targetPiPosAfterMoving: Vector3d

private case class TargetCalc(
    di: DesignInstance,
    pi: PartInstance,
    shooterPiPosition: Vector3d,
    targetPiPosAfterMoving: Vector3d
) extends Target:
  override val diRef = di.toRef
  override val piRef = pi.toRef
