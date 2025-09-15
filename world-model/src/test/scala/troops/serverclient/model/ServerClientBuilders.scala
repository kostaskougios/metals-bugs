package troops.serverclient.model

import world.model.Battleground
import world.model.DesignInstancesMap
import world.model.ReplayTime

object ServerClientBuilders:
  def gameDetails(
      id: String = "game-1-id",
      name: String = "game-name",
      maxX: Int = 10,
      maxY: Int = 10,
      step: Int = 4,
      zStep: Int = 8,
      waterBodies: Int = 1
  ) = GameDetails(
    id,
    name,
    maxX,
    maxY,
    step,
    zStep,
    waterBodies
  )

  def createdGame(responseNo: Long = 1, id: String = "game-1-id") = CreatedGame(responseNo, id)
  def createGame(details: GameDetails = gameDetails())            = CreateGame(details)
  def joinGame(id: String = "game-1")                             = JoinGame(id)

  def fullReplay(
      responseNo: Long = 1,
      time: ReplayTime = ReplayTime(0),
      diMap: DesignInstancesMap = DesignInstancesMap.Empty,
      battleground: Battleground = Battleground.Empty
  ) = FullFrame(
    responseNo,
    time,
    diMap,
    battleground
  )
