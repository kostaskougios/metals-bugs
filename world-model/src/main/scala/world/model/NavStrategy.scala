package world.model

trait NavStrategy:
  def shouldContinue(at: Coords, costSoFar: Double): Boolean
  def ignoreOccupiedHex(diMap: DesignInstancesMap, coords: Coords): Boolean

/** used to find reachable (within 1 turn) hexes
  */
object CostNavStrategy extends NavStrategy:
  override def shouldContinue(at: Coords, costSoFar: Double): Boolean       = costSoFar <= 1
  override def ignoreOccupiedHex(diMap: DesignInstancesMap, coords: Coords) = diMap(coords).forall(_.isOccupiedHexByThisDIPassable)

/** used by AI
  */
case class TargetCoordsNavStrategy(player: PlayerRef, target: Coords) extends NavStrategy:
  override def shouldContinue(at: Coords, costSoFar: Double): Boolean       = at != target && costSoFar < Double.PositiveInfinity
  override def ignoreOccupiedHex(diMap: DesignInstancesMap, coords: Coords) =
    diMap(coords).filter(_.isSamePlayer(player)).forall(_.isOccupiedHexByThisDIPassable)

/** used by player to find path to any coords
  */
case class OpenNavStrategy(player: PlayerRef) extends NavStrategy:
  override def shouldContinue(at: Coords, costSoFar: Double): Boolean       = costSoFar < Double.PositiveInfinity
  override def ignoreOccupiedHex(diMap: DesignInstancesMap, coords: Coords) =
    diMap(coords).filter(_.isSamePlayer(player)).forall(_.isOccupiedHexByThisDIPassable)
