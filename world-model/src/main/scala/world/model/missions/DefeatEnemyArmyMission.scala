package world.model.missions

import world.model.HumanPlayer
import world.model.PlayerRef
import world.model.TroopsGame
import world.model.design.SlotType
import world.model.given

final case class DefeatEnemyArmyMission(
    id: Int,
    enemyPlayer: PlayerRef,
    enemyPlayerName: String,
    isCompleted: Boolean = false,
    completedAtTick: Long = -1
) extends Mission:
  override def title(troopsGame: TroopsGame)       =
    s"Defeat [color=red]$enemyPlayerName[/color] Army"
  override def description(troopsGame: TroopsGame) =
    val dis  = troopsGame.diMap.getFor(enemyPlayer)
    val guns = dis.flatMap(_.parts(SlotType.Weapons)).map(_.partDef.name).distinct

    s"""
      |An enemy army has entered our territory.
      |
      |Defeat the enemy army, destroy all it's [color=red]${dis.size}[/color] troops. The enemy army is equipped with [color=green]${guns.mkString(
        ", "
      )}[/color] weapons.
    """.stripMargin.trim

  override def updateStatePerTurnOnServer(player: HumanPlayer, troopsGame: TroopsGame): TroopsGame =
    if troopsGame.diMap.getForIterable(enemyPlayer).isEmpty then
      val uMission = copy(isCompleted = true, completedAtTick = troopsGame.time.time)
      troopsGame |+ (player |+ uMission)
    else troopsGame
