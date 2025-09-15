package world.model.ai

import world.model.Coords
import world.model.PlayerRef
import world.model.TroopsGame
import world.model.given

trait AiStrategy:
  def runAi(troopsGame: TroopsGame): TroopsGame

case class AttackPlayerStrategy(aiPlayer: PlayerRef, targetPlayer: PlayerRef) extends AiStrategy:
  override def runAi(troopsGame: TroopsGame) =
    (for targetCoords <- troopsGame.diMap.getFor(targetPlayer).headOption.map(_.coords)
    yield moveTo(troopsGame, targetCoords)).getOrElse(troopsGame)

  def moveTo(troopsGame: TroopsGame, targetCoords: Coords): TroopsGame =
    val map   = troopsGame.map
    val diMap = troopsGame.diMap
    val dis   = diMap.getFor(aiPlayer).filter(di => di.canMove && di.movements.isEmpty)
    if dis.nonEmpty then
      val sz   = dis.size
      val avgX = dis.map(_.coords.x).sum / sz
      val avgZ = dis.map(_.coords.z).sum / sz
      val uDis = dis.map: di =>
        val dx = di.coords.x - avgX
        val dz = di.coords.z - avgZ
        val c  = targetCoords.addXZ(dx, dz)
        if c.isWithinMap(map) then di.aiMoveTo(troopsGame, c.withY(map.maxHeightAt(c.toXZ)))
        else di.aiMoveTo(troopsGame, targetCoords)
      troopsGame |++ uDis
    else troopsGame
