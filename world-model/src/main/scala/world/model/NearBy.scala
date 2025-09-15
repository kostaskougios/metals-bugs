package world.model

import org.easygame.maths.MathExt.HalfPi

case class NearBy(
    sw: CoordsXZ,
    se: CoordsXZ,
    w: CoordsXZ,
    e: CoordsXZ,
    nw: CoordsXZ,
    ne: CoordsXZ
):
  // CoordsXZ is cached and these too
  lazy val toList: List[CoordsXZ]                     = List(nw, ne, w, e, sw, se)
  lazy val toDirectionCoords: List[DirectionCoordsXZ] = List(
    DirectionCoordsXZ(Direction.NW, nw),
    DirectionCoordsXZ(Direction.NE, ne),
    DirectionCoordsXZ(Direction.W, w),
    DirectionCoordsXZ(Direction.E, e),
    DirectionCoordsXZ(Direction.SW, sw),
    DirectionCoordsXZ(Direction.SE, se)
  )
  def rotation(c: CoordsXZ): Double                   =
    if c == e then 0
    else if c == w then 0
    else if c == se then HalfPi / 2
    else if c == sw then -HalfPi / 2
    else if c == ne then -HalfPi / 2
    else if c == nw then HalfPi / 2
    else 0f

case class DirectionCoordsXZ(direction: Direction, coordsXZ: CoordsXZ)
