package troops.serverclient.model

final case class GameDetails(
    id: String,
    name: String,
    maxX: Int,
    maxY: Int,
    step: Int = 10,
    zStep: Int = 10,
    waterBodies: Int = 4
)
