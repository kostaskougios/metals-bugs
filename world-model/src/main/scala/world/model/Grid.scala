package world.model

import org.easygame.model.Vector3d
import world.model.Grid.*

object Grid:
  val MetersPerHex = 16d
  val Dx           = MetersPerHex * (2d * 3d / 4d + 0.2d)
  val Dy           = 4d  // the height of each hex. Note hexes have their center at the bottom
  val HalfDy       = Dy / 2
  val Dz           = 3 * MetersPerHex / 2
  val HexRenderDy  = -Dy // models center is at the bottom, we need to render them so that the top touches anything that sits on the hex

  // NOTE: mapToWorld returns the center position. worldToMap has to adjust calculations so that the center is taken into account

  def mapToWorldX(x: Int, z: Int): Double = x * Dx + ((Dx / 2) * (z % 2))
  def mapToWorldY(y: Int): Double         = Dy * y
  def mapToWorldZ(z: Int): Double         = z * Dz

  def worldToMapX(drawX: Double, drawZ: Double): Int =
    val z = worldToMapZ(drawZ)
    ((drawX + Dx / 2 - (Dx / 2) * (z % 2)) / Dx).toInt

  def worldToMapY(drawY: Double): Int =
    (if drawY >= 0 then drawY / Dy else drawY / Dy - 1).toInt

  def worldToMapZ(drawZ: Double): Int = ((drawZ + Dz / 2) / Dz).toInt

extension (v: Vector3d)
  def toCoords: Coords     = Coords(worldToMapX(v.x, v.z), worldToMapY(v.y), worldToMapZ(v.z))
  def toCoordsXZ: CoordsXZ = CoordsXZ(worldToMapX(v.x, v.z), worldToMapZ(v.z))
