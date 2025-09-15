package org.easygame.model

import godot.core.Basis
import godot.core.EulerOrder
import godot.core.Vector3
import godotlib.toEasyGame
import godotlib.toGodot
import org.easygame.maths.MathExt
import org.easygame.maths.MathExt.*

case class Vector3d private (x: Double, y: Double, z: Double):
  // optimizations
  lazy val cosRy = cos(y)
  lazy val sinRy = sin(y)
  lazy val cosRx = cos(x)
  lazy val sinRx = sin(x)
  lazy val cosRz = cos(z)
  lazy val sinRz = sin(z)

  def isOne: Boolean                      = x == 1.0 && y == 1.0 && z == 1.0
  def isZero: Boolean                     = x == 0 && y == 0 && z == 0
  def ~=(v: Vector3d, d: Double): Boolean =
    val a = (this - v).abs
    a.x < d && a.y < d && a.z < d

  def withX(x: Double): Vector3d                        = copy(x = x)
  def withXZ(x: Double, z: Double): Vector3d            = copy(x = x, z = z)
  def withY(y: Double): Vector3d                        = copy(y = y)
  def withZ(z: Double): Vector3d                        = copy(z = z)
  def addX(dx: Double): Vector3d                        = copy(x = x + dx)
  def addY(dy: Double): Vector3d                        = copy(y = y + dy)
  def addXZ(dx: Double, dz: Double): Vector3d           = copy(x = x + dx, z = z + dz)
  def addXY(dx: Double, dy: Double): Vector3d           = copy(x = x + dx, y = y + dy)
  def add(dx: Double, dy: Double, dz: Double): Vector3d = copy(x = x + dx, y = y + dy, z = z + dz)
  def addZ(dz: Double): Vector3d                        = copy(z = z + dz)
  def unary_- : Vector3d                                = Vector3d(-x, -y, -z)
  def inverseX: Vector3d                                = Vector3d(-x, y, z)
  def +(other: Vector3d): Vector3d                      =
    if isZero then other else if other.isZero then this else Vector3d(x + other.x, y + other.y, z + other.z)
  def -(other: Vector3d): Vector3d                      =
    Vector3d(x - other.x, y - other.y, z - other.z)
  def subtrackInvertedX(other: Vector3d): Vector3d      = Vector3d(-x + other.x, y - other.y, z - other.z)
  def *(scalar: Double): Vector3d                       = Vector3d(x * scalar, y * scalar, z * scalar)
  def multX(scalar: Double): Vector3d                   = Vector3d(x * scalar, y, z)
  def *(v: Vector3d): Vector3d                          =
    if isOne then v else if v.isOne then this else Vector3d(x * v.x, y * v.y, z * v.z)

  def /(v: Vector3d): Vector3d                                        = Vector3d(x / v.x, y / v.y, z / v.z)
  def /(scalar: Double): Vector3d                                     = Vector3d(x / scalar, y / scalar, z / scalar)
  def abs: Vector3d                                                   = Vector3d(MathExt.abs(x), MathExt.abs(y), MathExt.abs(z))
  def distance(to: Vector3d): Double                                  = math.sqrt(powOf2(to.x - x) + powOf2(to.y - y) + powOf2(to.z - z))
  def distanceToZero: Double                                          = distance(Vector3d.Zero)
  def length: Double                                                  = math.sqrt(x * x + y * y + z * z)
  def area: Double                                                    = x * y * z
  def normalizeToOne: Vector3d                                        = Vector3d(if x >= 0 then 1 else -1, if y >= 0 then 1 else -1, if z >= 0 then 1 else -1)
  def addButDontMovePastThis(v: Vector3d, target: Vector3d): Vector3d =
    val added = this + v
    Vector3d(
      if (added.x >= target.x && x <= target.x) || (added.x <= target.x && x >= target.x) then target.x else added.x,
      if (added.y >= target.y && y <= target.y) || (added.y <= target.y && y >= target.y) then target.y else added.y,
      if (added.z >= target.z && z <= target.z) || (added.z <= target.z && z >= target.z) then target.z else added.z
    )

  def maxCoord: Double = max(x, y, z)

  /** steps it will take if we keep on adding speed to this so that it reaches `to`. Note speed must be a speed that all x,y,z will reach `to` at the same step.
    */
  def stepsToPassBy(to: Vector3d, speed: Vector3d): Int =
    if speed.x == 0 then 0
    else
      val dv = (to.x - x) / speed.x
      dv.toInt

  /** adds speed to this until this reaches `to`
    */
  def approach(to: Vector3d, speed: Vector3d): Vector3d   =
    Vector3d(approach(x, to.x, speed.x), approach(y, to.y, speed.y), approach(z, to.z, speed.z))
  private def approach(x: Double, toX: Double, s: Double) =
    if x > toX then max(x + s, toX) else min(x + s, toX)

  /** Returns a vector that can be used as the speed in order to move towards another vector and how many times the vector has to be added for this to reach
    * target
    */
  def dSpeed(target: Vector3d, speed: Double): (Vector3d, Int) =
    val dv  = target - this
    val dva = dv.abs
    val m   = max(dva.x, dva.y, dva.z)
    val s   = speed / m
    (
      Vector3d(
        dv.x * s,
        dv.y * s,
        dv.z * s
      ),
      (m / speed).toInt
    )
  // like dSpeed but calculates only the steps
  def stepsToReachTarget(target: Vector3d, speed: Double)      =
    val dv  = target - this
    val dva = dv.abs
    val m   = max(dva.x, dva.y, dva.z)
    (m / speed).toInt

  def degreesToRadians: Vector3d = *(PiBy180)

  def rotationOnYAngleToFace(faceTowards: Vector3d): Double =
    val dPos  = this - faceTowards
    val theta = -atan2(dPos.z, dPos.x) - HalfPi
    theta

  /** calculates global coords for a vector B whose parent A is rotated
    */
  def positionRotated(rotation: Vector3d): Vector3d =
    if isZero then rotation
    else if rotation.isZero then this
    else
      val basis = Basis(rotation.toGodot)

      val result = basis.xform(Vector3(x, y, z))
      // Return the final transformed coordinates
      Vector3d(result.getX, result.getY, result.getZ)

  def rotationRotated(rotation: Vector3d): Vector3d =
    if isZero then rotation
    else if rotation.isZero then this
    else
      val parentBasis = Basis.Companion.fromEuler(rotation.toGodot, EulerOrder.YXZ)
      val childBasis  = Basis.Companion.fromEuler(this.toGodot, EulerOrder.YXZ)

      val globalBasis = parentBasis.times(childBasis)

      val globalRotation = globalBasis.getEuler(EulerOrder.YXZ)
      globalRotation.toEasyGame

  /** Is this vector close to v (all coords less that d far away)
    */
  def isCloseTo(v: Vector3d, d: Float): Boolean = MathExt.abs(v.x - x) <= d && MathExt.abs(v.y - y) <= d && MathExt.abs(v.z - z) <= d
  def avg: Double                               = (x + y + z) / 3

  def moveForward(speed: Double, viewAngle: Double): Vector3d =
    copy(
      x = x + speed * sin(viewAngle),
      z = z + speed * cos(viewAngle)
    )

  def toSummaryString: String = f"($x%.2f,$y%.2f,$z%.2f)"

object Vector3d:
  def apply(d: Double): Vector3d = Vector3d(d, d, d)
  def onX(x: Double): Vector3d   = Vector3d(x, 0, 0)
  def onY(y: Double): Vector3d   = Vector3d(0, y, 0)
  def onZ(z: Double): Vector3d   = Vector3d(0, 0, z)

  val Zero      = new Vector3d(0, 0, 0)
  val NormalOnX = Vector3d(Pi / 2, 0, 0)
  val NormalOnY = Vector3d(0, Pi / 2, 0)
  val NormalOnZ = Vector3d(0, 0, Pi / 2)
  val UnitXYZ   = new Vector3d(1, 1, 1)
  val One       = UnitXYZ
  val Two       = Vector3d(2, 2, 2)
  val Three     = Vector3d(3, 3, 3)
  val UnitX     = Vector3d(1, 0, 0)
  val UnitY     = Vector3d(0, 1, 0)
  val UnitZ     = Vector3d(0, 0, 1)

  def apply(x: Double, y: Double, z: Double): Vector3d =
    if x == 0.0 && y == 0.0 && z == 0.0 then Zero
    else if x == 1.0 && y == 1.0 && z == 1.0 then One
    else
//      game.utils.Statistics.inc("Vector3d")
      new Vector3d(x, y, z)

  given [A](using num: Numeric[A]): Conversion[(A, A, A), Vector3d] with
    def apply(t: (A, A, A)): Vector3d =
      Vector3d(num.toDouble(t._1), num.toDouble(t._2), num.toDouble(t._3))

extension (s: IterableOnce[Vector3d])
  def sumVectors: Vector3d     = if s.iterator.isEmpty then Vector3d.Zero else s.iterator.reduce(_ + _)
  def productVectors: Vector3d = s.iterator.reduce(_ * _)
