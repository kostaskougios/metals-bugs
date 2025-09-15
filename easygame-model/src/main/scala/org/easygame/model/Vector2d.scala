package org.easygame.model

final case class Vector2d(x: Double, y: Double):
  def addX(dx: Int): Vector2d           = copy(x + dx)
  def addXY(dx: Int, dy: Int): Vector2d = Vector2d(x + dx, y + dy)
