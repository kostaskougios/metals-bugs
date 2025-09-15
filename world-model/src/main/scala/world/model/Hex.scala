package world.model

import game.model.Id
import org.easygame.model.HitBox
import org.easygame.model.Vector3d
import world.model.Grid.HalfDy
import world.model.WeatherModifications.Snow

final case class Hex(
    coords: Coords,
    hexDef: HexDef,
    objectsOnTop: List[SurfaceObject] = Nil,
    weatherModifications: WeatherModifications = WeatherModifications.None,
    impassable: Boolean = false
) extends Id[Coords, Hex]:
  export hexDef.icon
  override def id       = coords
  def modelName: String =
    weatherModifications match
      case WeatherModifications.None => hexDef.modelName
      case WeatherModifications.Snow => "snow"

  def isSameTypeAs(h: Hex): Boolean           = hexDef.isSameTypeAs(h.hexDef)
  def isWater: Boolean                        = hexDef.isWater
  def isUndefined: Boolean                    = hexDef.isUndefined
  def isGrass: Boolean                        = hexDef.isGrass
  def isMud: Boolean                          = hexDef.isMud
  // 1.0 for grass, 2.0 for mud etc
  def moveCost: Double                        = if impassable then Double.NaN else hexDef.moveCost * weatherModifications.moveCostMultiplier
  def addObjectOnTop(so: SurfaceObject): Hex  = copy(objectsOnTop = objectsOnTop :+ so)
  def withObjectOnTop(so: SurfaceObject): Hex = copy(objectsOnTop = List(so))

  def withCoords(coords: Coords): Hex                        = copy(coords = coords)
  def withHexDef(hd: HexDef): Hex                            = copy(hexDef = hd)
  def withWeatherModification(wm: WeatherModifications): Hex = copy(weatherModifications = wm)
  def withSnow: Hex                                          = withWeatherModification(WeatherModifications.Snow)
  def isSnow: Boolean                                        = weatherModifications == Snow
  def withImpassable(i: Boolean): Hex                        = copy(impassable = i)

  lazy val position: Vector3d =
    val xp = Grid.mapToWorldX(coords.x, coords.z)
    val yp = Grid.mapToWorldY(coords.y)
    val zp = Grid.mapToWorldZ(coords.z)
    Vector3d(xp, yp, zp)

  lazy val toHitBoxes: List[HitBox[Id[?, ?]]] = {
    // hexes center is at the bottom center of the model, hitbox center is at the center of the box, so we need to adjust
    // Note: x&z are aligned
    HitBox(position.addY(-HalfDy), Vector3d.Zero, hexDef.hitBoxSz, this) :: toObjectsOnTopHitBoxes
  }

  def toObjectsOnTopHitBoxes: List[HitBox[Id[?, ?]]] =
    objectsOnTop.flatMap: o =>
      o.hitBoxModels.map: m =>
        val sz = m.size.get
        HitBox(position.addY(-HalfDy) + m.position.positionRotated(o.rotation), o.rotation + m.rotation, sz, o)

  def toSummaryString: String = s"Hex(${hexDef.name},${coords.toSummaryString})"
object Hex:
  def water(coords: Coords) = Hex(coords, HexDef.Water)
  def grass(coords: Coords) = Hex(coords, HexDef.Grass)
  def mud(coords: Coords)   = Hex(coords, HexDef.Mud)
  val Undefined             = Hex(Coords.Zero, HexDef.Undefined)
  val WorldEdge             = Hex(Coords.Zero, HexDef.WorldEdge)
