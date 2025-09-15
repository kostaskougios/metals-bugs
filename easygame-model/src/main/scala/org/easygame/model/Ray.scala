package org.easygame.model

case class Ray(from: Vector3d, to: Vector3d)

object Ray:
  val Empty = Ray(Vector3d.Zero, Vector3d.Zero)
