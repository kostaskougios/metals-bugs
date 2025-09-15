package world.model.missions

import world.model.PlayerRef
import world.model.TroopsGame
import world.model.changes.*

final case class MoveTroopMission(id: Int, playerRef: PlayerRef, isCompleted: Boolean = false, completedAtTurn: Int = -1, completedAtTick: Long = -1)
    extends Mission:
  override def title(troopsGame: TroopsGame)       = "Move a troop"
  override def description(troopsGame: TroopsGame) = """
  |Left click on a troop, then right click on the target hex that you want the troop to move to.
  |
  |The max range for 1 turn will be visible when you left click the troop.
  """.stripMargin.trim

  override def checkStatePerFrameOnClient(troopsGame: TroopsGame, tick: Long) =
    val hasMoving = troopsGame.diMap.getFor(playerRef).exists(_.isMoving)
    if hasMoving then
      List(
        MissionChange(playerRef, copy(isCompleted = true, completedAtTick = tick))
      )
    else Nil
