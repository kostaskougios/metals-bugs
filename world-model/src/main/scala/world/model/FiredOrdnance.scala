package world.model

import game.model.Id
import game.model.Key
import org.easygame.model.Vector3d
import world.model.capabilities.AttackCapability
import world.model.ordnance.OrdnanceDef

case class FiredOrdnance(
    id: Int,
    shooter: DesignInstanceRef,
    shooterCoordsAtTimeOfShoot: Coords,
    shotByAttackCapability: AttackCapability,
    targetDi: DesignInstanceRef,
    ordnanceDef: OrdnanceDef,
    position: Vector3d,
    targetPosition: Vector3d,
    speed: Vector3d,
    rotation: Vector3d,
    firedTime: ReplayTime,
    remainingDistanceToTravel: Double
) extends Id[Int, FiredOrdnance]:
  def coords: Coords                             = position.toCoords
  def withPosition(pos: Vector3d): FiredOrdnance = copy(position = pos)
  def moveBy(speed: Vector3d): FiredOrdnance = copy(position = position + speed, remainingDistanceToTravel = remainingDistanceToTravel - speed.distanceToZero)
  def resetTime: FiredOrdnance               = copy(firedTime = firedTime - 1)
  def toSummaryString: String                = s"FiredOrdnance($id, coords:$coords, position:$position, ordnanceDef:$ordnanceDef)"

object FiredOrdnance:
  given Key[Coords, FiredOrdnance] with
    def key(fo: FiredOrdnance) = fo.coords
