package world.model

import game.collections.Cache3D
import game.collections.avg
import game.model.Id
import org.easygame.maths.MathExt.max
import org.easygame.maths.MathExt.min
import org.easygame.model.Vector3d

case class Coords private (x: Int, y: Int, z: Int) extends IsXZCoord with Id[Coords, Coords]:
  override def id: Coords = this

  val toXZ: CoordsXZ = CoordsXZ(x, z)

  def +(c: Coords): Coords            = Coords.apply(x + c.x, y + c.y, z + c.z)
  def -(c: Coords): Coords            = Coords.apply(x - c.x, y - c.y, z - c.z)
  def addXZ(dx: Int, dz: Int): Coords = Coords.apply(x = x + dx, y, z = z + dz)
  def withY(y: Int): Coords           = Coords.apply(x, y, z)
  def withX(x: Int): Coords           = Coords.apply(x, y, z)
  def withZ(z: Int): Coords           = Coords.apply(x, y, z)

  def downY: Coords       = withY(y - 1)
  def upY: Coords         = withY(y + 1)
  def mapToWorldX: Double = Grid.mapToWorldX(x, z)
  def mapToWorldY: Double = Grid.mapToWorldY(y)
  def mapToWorldZ: Double = Grid.mapToWorldZ(z)

  val toWorldXYZ: Vector3d =
    val xp = Grid.mapToWorldX(x, z)
    val yp = Grid.mapToWorldY(y)
    val zp = Grid.mapToWorldZ(z)
    Vector3d(xp, yp, zp)

  def isWithinMap(map: Map3D): Boolean                         = map.isWithinMap(x, z)
  def coordsForBox(endCoords: Coords, map: Map3D): Set[Coords] = (for
    x <- min(x, endCoords.x) to max(x, endCoords.x)
    z <- min(z, endCoords.z) to max(z, endCoords.z)
  yield map(x, z).values.map(_.coords)).flatten.toSet

  def toTuple: (Int, Int, Int) = (x, y, z)
  def toSummaryString: String  = s"($x,$y,$z)"

object Coords:
  private val cache = Cache3D[Coords](1000, 1000, 40, 20): (x, y, z) =>
    new Coords(x, y, z)

  val Zero = Coords(0, 0, 0)

  def apply(x: Int, y: Int, z: Int): Coords =
    if x >= 0 && z >= 0 then cache(x, y, z) else new Coords(x, y, z)

  def center(coords: Seq[Coords]): Coords =
    Coords(
      coords.map(_.x).avg,
      coords.map(_.y).avg,
      coords.map(_.z).avg
    )

  given Conversion[(Int, Int, Int), Coords] with
    def apply(tuple: (Int, Int, Int)): Coords = Coords(tuple._1, tuple._2, tuple._3)
