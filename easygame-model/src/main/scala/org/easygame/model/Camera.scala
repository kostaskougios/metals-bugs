package org.easygame.model

import org.easygame.maths.MathExt.*

trait Camera:
  def name: String
  def width: Int
  def height: Int

case class NormalCamera(
    name: String,
    width: Int,
    height: Int,
    frustumPerspective: FrustumPerspective,
    location: Vector3d,
    lookAt: LookAt
) extends Camera

case class ParallelProjectionCamera(
    name: String,
    width: Int,
    height: Int,
    frustum: Frustum
) extends Camera

case class Frustum(near: Float, far: Float, left: Float, right: Float, top: Float, bottom: Float)

case class FrustumPerspective(
    fovY: Float,
    aspect: Float,
    near: Float,
    far: Float
)

case class LookAt(pos: Vector3d, worldUpVector: Vector3d)
object LookAt:
  def byAngle(x0: Double, z0: Double, r: Double, th: Double, worldUpVector: Vector3d = Vector3d.UnitY): LookAt =
    val pos = Vector3d(
      x0 + r * sin(th),
      0,
      z0 + r * cos(th)
    )
    LookAt(pos, worldUpVector)

object Camera:
  def standard(
      name: String,
      width: Int,
      height: Int,
      location: Vector3d = Vector3d(0, 0, 10),
      lookAt: LookAt = LookAt(Vector3d(0, 0, 0), Vector3d.UnitZ)
  ) =
    NormalCamera(
      name,
      width,
      height,
      FrustumPerspective(45f, width.toFloat / height, 1f, 1000f),
      location,
      lookAt
    )
