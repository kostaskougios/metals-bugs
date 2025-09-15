package world.model

import world.model.WorldBuilders.humanPlayer

object CommonExamples:
  val Player1    = humanPlayer("player-1-id", money = 1000)
  val Player2    = humanPlayer("player-2-id", money = 1000)
  val Player1Ref = PlayerRef(Player1.id)
  val Player2Ref = PlayerRef(Player2.id)
