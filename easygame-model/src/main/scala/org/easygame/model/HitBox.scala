package org.easygame.model

import org.easygame.maths.MathExt.*
import org.easygame.model.HitBoxes.MinHitBoxSz

final case class HitBox[M](
    centerPosition: Vector3d, // hitbox's center
    rotation: Vector3d,
    size: Vector3d,
    model: M
):
  def scale(v: Vector3d): HitBox[M] = copy(centerPosition = centerPosition * v, size = size * v)

  def withModel[MO](m: MO): HitBox[MO] = HitBox(centerPosition, rotation, size, m)

  def maxSizeDimension: Double = max(size.x, size.y, size.z)

  def isInside(at: Vector3d): Boolean =
    val x  = -at.x + centerPosition.x
    val y  = at.y - centerPosition.y
    val z  = at.z - centerPosition.z
    // Step 1: Rotate around Y-axis (Yaw)
    val x1 = x * rotation.cosRy + z * rotation.sinRy
    val y1 = y
    val z1 = -x * rotation.sinRy + z * rotation.cosRy

    // Step 2: Rotate around X-axis (Pitch)
    val x2 = x1
    val y2 = y1 * rotation.cosRx - z1 * rotation.sinRx
    val z2 = y1 * rotation.sinRx + z1 * rotation.cosRx

    // WARNING:NOT sure if the following are correct
    // Step 3: Rotate around Z-axis (Roll)
    val x3 = x2 * rotation.cosRz - y2 * rotation.sinRz
    val y3 = x2 * rotation.sinRz + y2 * rotation.cosRz
    val z3 = z2

    // Check if the point is within the box's bounds
    val halfW = max(size.x, MinHitBoxSz) / 2
    val halfH = max(size.y, MinHitBoxSz) / 2
    val halfL = max(size.z, MinHitBoxSz) / 2

    x3 >= -halfW && x3 <= halfW &&
    y3 >= -halfH && y3 <= halfH &&
    z3 >= -halfL && z3 <= halfL

  def toSummaryString: String = s"HitBox($centerPosition,$rotation,$size)"
