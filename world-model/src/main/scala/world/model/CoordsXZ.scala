package world.model

import scala.annotation.tailrec

import game.collections.Array2DCache
import org.easygame.maths.MathExt.powOf2
import world.model.Types.DistanceInHexes

trait IsXZCoord:
  def x: Int
  def z: Int
  def distanceXZ(to: IsXZCoord): DistanceInHexes = powOf2(x - to.x) + powOf2(z - to.z)

  /** @return
    *   all nearby coordinates for this hex
    */
  lazy val nearbyXZ: NearBy              =
    val cy = z % 2
    NearBy(
      CoordsXZ(x - 1 + cy, z - 1),
      CoordsXZ(x + cy, z - 1),
      CoordsXZ(x - 1, z),
      CoordsXZ(x + 1, z),
      CoordsXZ(x - 1 + cy, z + 1),
      CoordsXZ(x + cy, z + 1)
    )
  def facingFor(to: CoordsXZ): Direction =
    val n = nearbyXZ
    if to == n.sw then Direction.SW
    else if to == n.se then Direction.SE
    else if to == n.e then Direction.E
    else if to == n.w then Direction.W
    else if to == n.ne then Direction.NE
    else if to == n.nw then Direction.NW
    else throw new IllegalArgumentException(s"not nearby, this=$this , to=$to")

case class CoordsXZ private (x: Int, z: Int) extends IsXZCoord:
  def incX: CoordsXZ       = CoordsXZ(x + 1, z)
  def decX: CoordsXZ       = CoordsXZ(x - 1, z)
  def andY(y: Int): Coords = Coords(x, y, z)

  /** nearby XZ coords
    *
    * @param maxDistance
    *   maximum distance
    * @param map
    *   needed for checks if xz inside map
    * @return
    *   Set[CoordsXZ]
    */
  def nearbyXZ(maxDistance: Int, map: Map3D, shouldVisit: CoordsXZ => Boolean = _ => true): Set[CoordsXZ] =
    @tailrec
    def c(d: Int, at: Seq[CoordsXZ], visited: Set[CoordsXZ]): Set[CoordsXZ] =
      if d == 0 then visited
      else
        val toVisit = at.flatMap(_.nearbyXZ.toList).filter(cxz => map.isWithinMap(cxz) && !visited(cxz) && shouldVisit(cxz))
        c(d - 1, toVisit, visited ++ toVisit)
    if maxDistance == 0 then Set.empty else c(maxDistance - 1, Seq(this), Set(this))

  def toPlayerReadableString: String = s"($x,$z)"

object CoordsXZ:
  private val cache = Array2DCache.prepopulated[CoordsXZ](1000, 1000, (x, z) => new CoordsXZ(x, z))

  def apply(x: Int, z: Int): CoordsXZ =
    if x < 0 || z < 0 then new CoordsXZ(x, z) else cache(x, z)

  given Conversion[(Int, Int), CoordsXZ] with
    def apply(tuple: (Int, Int)): CoordsXZ = CoordsXZ(tuple._1, tuple._2)
