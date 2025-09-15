package world.model
import game.model.Id

case class Route(
    id: Int, // unique per player
    name: String,
    waypoints: List[Waypoint]
) extends Id[Int, Route]:
  def toRef: RouteRef                                 = RouteRef(id)
  def addWaypoint(at: Int, coordsXZ: CoordsXZ): Route =
    copy(
      waypoints = (waypoints.take(at) :+ Waypoint(coordsXZ, Nil)) ::: waypoints.drop(at)
    )

  def removeWaypoint(idx: Int): Route =
    copy(
      waypoints = waypoints.take(idx) ::: waypoints.drop(idx + 1)
    )

case class RouteRef(id: Int) extends Id[Int, Route]

case class Waypoint(
    coordsXZ: CoordsXZ,
    orders: List[WaypointOrders]
)

trait WaypointOrders

case class WaitWaypointOrder(timeInSeconds: Int) extends WaypointOrders
