package world.model

import scala.annotation.tailrec

import game.collections.FastList.listOf
import world.model.Navigation.MaxDIsPerHex
import world.model.Navigation.MaxPassableHeight
import world.model.capabilities.MoveCapability

class Navigation(
    val from: Coords,
    troopsGame: TroopsGame,
    moveCapability: MoveCapability,
    navStrategy: NavStrategy,
    toVisitNext: List[Coords],
    paths: Map[Coords, List[Movement]]
):
  import troopsGame.{diMap, map}
  def pathExists(to: Coords): Boolean = paths.contains(to)

  /** head of the list is the target coordinate, tail of the list is the starting coord
    */
  def navigateTo(c: Coords): List[Movement]                  = paths(c)
  def navigateToOpt(c: Coords): Option[List[Movement]]       = paths.get(c)
  def ++(targets: Seq[(Coords, List[Movement])]): Navigation = new Navigation(from, troopsGame, moveCapability, navStrategy, toVisitNext, paths ++ targets)
  def withToVisitNext(n: List[Coords]): Navigation           = new Navigation(from, troopsGame, moveCapability, navStrategy, n, paths)

  def reachable: Set[Coords]     = paths.keySet
  def toHumanReadable: String    =
    paths
      .map: (c, path) =>
        s"${c.toSummaryString} : ${path.map(_.toSummaryString).mkString(" <- ")}"
      .mkString("\n")
  def distanceTo(c: Coords): Int = paths(c).size

  @tailrec final def nav(steps: Int): Navigation =
    if steps > 0 then
      val (newToVisit, newVisitedSoFar) = toVisitNext.foldLeft((List.empty[Coords], this)):
        case ((path, visited), at) =>
          val pathSoFar  = visited.navigateTo(at)
          val h          = map(at)
          val costForHex = 1 / moveCapability.movesHexesPerTurnOn(h)
          val costSoFar  = costForHex + pathSoFar.head.cost
          if navStrategy.shouldContinue(at, costSoFar) then
            val nearBy     = at.toXZ.nearbyXZ.toList
            val nearByAndZ = nearBy.flatMap: c =>
              for y <- at.y - MaxPassableHeight to at.y + MaxPassableHeight yield c.andY(y)
            val nonVisited =
              nearByAndZ
                .filter: coords =>
                  map.isHexAtCoordsNavigableAndNotBlockedByAHexAboveIt(coords) && navStrategy.ignoreOccupiedHex(diMap, coords) && diMap(
                    coords
                  ).size < MaxDIsPerHex && !visited.pathExists(coords)
            val newPaths   = nonVisited.map: c =>
              (c, Movement(c, costSoFar) :: pathSoFar)
            (nonVisited ::: path, visited ++ newPaths)
          else (path, visited)
      if newToVisit.isEmpty then newVisitedSoFar.withToVisitNext(Nil)
      else newVisitedSoFar.withToVisitNext(newToVisit.distinct).nav(steps - 1)
    else this

object Navigation:
  val MaxPassableHeight = 1
  val MaxDIsPerHex      = 2

  def apply(troopsGame: TroopsGame, from: Coords, moveCapability: MoveCapability, navStrategy: NavStrategy, steps: Int) =
    new Navigation(from, troopsGame, moveCapability, navStrategy, listOf(from), Map(from -> List(Movement(from, 0)))).nav(steps)
