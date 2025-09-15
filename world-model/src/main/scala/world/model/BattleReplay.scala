package world.model

import world.generator.RandomNumberGenerator
import world.model.capabilities.AttackCapability
import world.model.design.SlotType

class BattleReplay(rng: RandomNumberGenerator):
  private val battleReplayShooting = BattleReplayShooting(rng)

  def calcFrame(troopsGame: TroopsGame, replayCache: ReplayCache, targets: TargetingResults): TroopsGame =
    val wDestrTG = removeExplosions(removeDestroyed(troopsGame))
    val tg       = battleReplayShooting.moveOrdnance(wDestrTG)
    val tgd      = battleReplayShooting.ordnanceHits(tg, replayCache)
    targets
      .foldLeft(tgd):
        case (troopsGame, (cap, target)) =>
          battleReplayShooting.shoot(troopsGame, cap, target)

  private val StartSink                                   = -1000
  def removeDestroyed(troopsGame: TroopsGame): TroopsGame =
    val time       = troopsGame.time
    val sinkingDis = troopsGame.diMap.designInstancesIterable
      .filter(di => di.isDestroyed && di.rootPartInstance.workProgress.lastHitAt - time.time < StartSink)
      .map: di =>
        di.withPosition(di.positionAsPerCoords.position.addY((-di.rootPartInstance.workProgress.lastHitAt.time + StartSink + time.time) / -100.0))
    val uDiMap     = sinkingDis.foldLeft(troopsGame.diMap): (diMap, di) =>
      if di.rootPartInstance.workProgress.lastHitAt.time - time.time < StartSink - 1000 then diMap - di
      else diMap |+ di
    troopsGame.withDiMap(uDiMap)

  def removeExplosions(tg: TroopsGame): TroopsGame =
    tg.withExplosions(
      tg.battleground.explosions.filter(_.impactTime.time + 2 > tg.time.time)
    )
object BattleReplay:
  val FiringNodeName = List(SlotType.FiringNodeName)

case class AttackCap(player: Player, attackerDiRef: DesignInstanceRef, attackerPiRef: PartInstanceRef, cap: AttackCapability, nearByXZ: Set[CoordsXZ])
