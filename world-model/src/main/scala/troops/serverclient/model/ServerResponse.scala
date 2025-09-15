package troops.serverclient.model

import world.model.*
import world.model.notifications.Notification

sealed trait ServerResponse:
  def responseNo: Long
  def as[A <: ServerResponse] = asInstanceOf[A]

case class CreatedGame(responseNo: Long, id: String)                                                    extends ServerResponse:
  def join = JoinGame(id)

  // map
case class FullMap(responseNo: Long, map: Map3D, diMap: DesignInstancesMap, battleground: Battleground) extends ServerResponse

// players
case class FullPlayer(responseNo: Long, player: Player)             extends ServerResponse
case class FullTroopsGame(responseNo: Long, troopsGame: TroopsGame) extends ServerResponse

// in-game

case class DesignInstanceUpdate(responseNo: Long, designInstance: DesignInstance)                           extends ServerResponse
/* used to update dis when a di is removed */
case class CoordsAndDesignInstance(responseNo: Long, coords: Coords, designInstances: List[DesignInstance]) extends ServerResponse
case class FullFrame(
    responseNo: Long,
    time: ReplayTime,
    diMap: DesignInstancesMap,
    battleground: Battleground
) extends ServerResponse

case class FrameUpdate(
    responseNo: Long,
    time: ReplayTime,
    disUpdated: Seq[DesignInstance],
    disUnchanged: Seq[Int],
    battleground: Battleground
) extends ServerResponse

case class NewNotifications(responseNo: Long, player: PlayerRef, notifications: Seq[Notification]) extends ServerResponse

case class GameSpeedChanged(responseNo: Long, gameSpeed: GameSpeed) extends ServerResponse

case class Message(responseNo: Long, text: String) extends ServerResponse
