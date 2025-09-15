package world.model
import org.easygame.model.Vector3d
import world.model.design.IsPart

case class PositionRotationScale(position: Vector3d, rotation: Vector3d, scale: Vector3d)
case class PositionRotationScalePart[A <: IsPart[A]](position: Vector3d, rotation: Vector3d, scale: Vector3d, part: A)
