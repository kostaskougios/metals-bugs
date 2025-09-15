package world.model

import world.model.missions.Mission

final case class DummyMission(
    id: Int,
    isCompleted: Boolean,
    completedAtTurn: Int,
    completedAtTick: Long,
    updateStatePerTurnF: (player: HumanPlayer, troopsGame: TroopsGame) => TroopsGame
) extends Mission:
  override def title(troopsGame: TroopsGame)                                               = "DummyMission"
  override def description(troopsGame: TroopsGame)                                         = "DummyMission desc"
  override def updateStatePerTurnOnServer(player: HumanPlayer, troopsGame: TroopsGame): TroopsGame = updateStatePerTurnF(player, troopsGame)
